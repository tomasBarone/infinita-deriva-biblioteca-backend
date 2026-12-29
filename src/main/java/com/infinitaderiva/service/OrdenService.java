package com.infinitaderiva.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infinitaderiva.dto.DetalleOrdenRequest;
import com.infinitaderiva.dto.OrdenResponseDTO;
import com.infinitaderiva.event.LibroReservadoEvent;
import com.infinitaderiva.event.OrdenCreadaEvent;
import com.infinitaderiva.model.DetalleOrden;
import com.infinitaderiva.model.Libro;
import com.infinitaderiva.model.Orden;
import com.infinitaderiva.model.UserEntity;
import com.infinitaderiva.repository.LibroRepository;
import com.infinitaderiva.repository.OrdenRepository;
import com.infinitaderiva.repository.OrdenUsuarioProjection;
import com.infinitaderiva.repository.UserRepository;

@Service
public class OrdenService {

  
	
	
	
	private final OrdenRepository ordenRepository;
    private final LibroRepository libroRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    private static final int MAX_RESERVAS_ACTIVAS = 4;
    private static final int DIAS_PRESTAMO = 14;

    public OrdenService(
            OrdenRepository ordenRepository,
            LibroRepository libroRepository,
            ApplicationEventPublisher eventPublisher,
            UserRepository userRepository) {
        this.ordenRepository = ordenRepository;
        this.libroRepository = libroRepository;
        this.eventPublisher = eventPublisher;
        this.userRepository = userRepository;
    }

  
    
    
    
    
    
    @Transactional
    public Orden crearSolicitud(List<DetalleOrdenRequest> items, String identificadorUsuario) {
        UserEntity usuario = buscarUsuarioPorIdentificador(identificadorUsuario);

        List<String> estadosActivos = List.of("PENDIENTE", "APROBADA");

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("La solicitud debe contener al menos una obra.");
        }

        long activosActuales = ordenRepository.contarEjemplaresActivosPorUsuario(usuario.getId(), estadosActivos);
        long nuevosSolicitados = items.stream()
                .mapToLong(i -> i.getCantidad() != null ? i.getCantidad() : 1L)
                .sum();

        if (activosActuales + nuevosSolicitados > MAX_RESERVAS_ACTIVAS) {
            long disponibles = Math.max(0, MAX_RESERVAS_ACTIVAS - activosActuales);
            throw new IllegalStateException(
                    "Alcanzaste el límite máximo de " + MAX_RESERVAS_ACTIVAS
                    + " reservas activas simultáneas. Cupo disponible actual: " + disponibles + ".");
        }

        for (DetalleOrdenRequest item : items) {
            if (ordenRepository.existeOrdenActivaParaLibro(usuario.getId(), item.getLibroId(), estadosActivos)) {
                throw new IllegalStateException(
                        "Ya tenés una solicitud o reserva activa para esta obra");
            }
        }

        Orden orden = new Orden();
        orden.setEstado("PENDIENTE");
        orden.setUsuario(usuario);

        List<DetalleOrden> detalles = items.stream().map(item -> {
            Libro libro = libroRepository.findById(item.getLibroId())
                    .orElseThrow(() -> new RuntimeException("El libro con ID: " + item.getLibroId() + " no existe"));

            if (libro.getEjemplares() < item.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente para el libro: " + libro.getTitulo()
                        + ". Disponible: " + libro.getEjemplares() + ", Solicitado: " + item.getCantidad());
            }

            return new DetalleOrden(libro, item.getCantidad());
        }).collect(Collectors.toList());

        orden.getDetalles().addAll(detalles);
        orden.calcularTotal();

        Orden ordenGuardada = ordenRepository.save(orden);
        eventPublisher.publishEvent(new OrdenCreadaEvent(ordenGuardada, usuario.getEmail()));

        return ordenGuardada;
    }



    
    
    
    @Transactional
    public OrdenResponseDTO aprobarSolicitud(Long ordenId, String identificadorUsuario) {
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new RuntimeException("La Solicitud con ID: " + ordenId + " no existe."));
        UserEntity usuarioAutenticado = buscarUsuarioPorIdentificador(identificadorUsuario);

        if (!"PENDIENTE".equals(orden.getEstado())) {
            throw new IllegalStateException(
                    "Solo se pueden aprobar solicitudes en estado PENDIENTE. Estado actual: " + orden.getEstado());
        }

        for (DetalleOrden detalle : orden.getDetalles()) {
            Libro libro = libroRepository.findById(detalle.getLibro().getId())
                    .orElseThrow(() -> new RuntimeException("El libro con ID " + detalle.getLibro().getId() + " no existe."));

            if (libro.getEjemplares() < detalle.getCantidad()) {
                throw new IllegalStateException("Stock insuficiente al aprobar para: " + libro.getTitulo());
            }

            eventPublisher.publishEvent(new LibroReservadoEvent(libro.getId(), detalle.getCantidad()));
        }

        if (orden.getUsuario() == null) {
            orden.setUsuario(usuarioAutenticado);
        }

        LocalDateTime ahora = LocalDateTime.now();
        orden.setEstado("APROBADA");
        orden.setFechaAprobacion(ahora);
        orden.setFechaVencimiento(ahora.plusDays(DIAS_PRESTAMO));
        ordenRepository.save(orden);

        OrdenResponseDTO ordenResponse = new OrdenResponseDTO();
        ordenResponse.setId(orden.getId());
        ordenResponse.setEstado(orden.getEstado());
        ordenResponse.setUsuario(orden.getUsuario().getUsername());
        ordenResponse.setFechaCreacion(orden.getFechaCreacion());
        ordenResponse.setFechaAprobacion(orden.getFechaAprobacion());
        ordenResponse.setFechaVencimiento(orden.getFechaVencimiento());
        ordenResponse.setFechaDevolucion(orden.getFechaDevolucion());

        return ordenResponse;
    }

   
    
    
    
    
    @Transactional
    public OrdenResponseDTO rechazarOrden(Long ordenId, String identificadorUsuario) {
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada con ID: " + ordenId));

        UserEntity usuarioAutenticado = buscarUsuarioPorIdentificador(identificadorUsuario);

        if (!"PENDIENTE".equals(orden.getEstado())) {
            throw new IllegalStateException(
                    "Solo se pueden rechazar solicitudes en estado PENDIENTE. Estado actual: " + orden.getEstado());
        }

        if (orden.getUsuario() == null) {
            orden.setUsuario(usuarioAutenticado);
        }

        orden.setEstado("RECHAZADA");
        ordenRepository.save(orden);

        OrdenResponseDTO ordenResponse = new OrdenResponseDTO();
        ordenResponse.setId(orden.getId());
        ordenResponse.setEstado(orden.getEstado());
        ordenResponse.setUsuario(orden.getUsuario().getUsername());
        ordenResponse.setFechaCreacion(orden.getFechaCreacion());
        ordenResponse.setFechaAprobacion(orden.getFechaAprobacion());
        ordenResponse.setFechaVencimiento(orden.getFechaVencimiento());
        ordenResponse.setFechaDevolucion(orden.getFechaDevolucion());

        return ordenResponse;
    }

    
    
    
    
    @Transactional(readOnly = true)
    public Page<OrdenResponseDTO> listarTodas(String estado, Pageable pageable) {
        String estadoNormalizado = (estado != null && !estado.isBlank() && !"TODAS".equalsIgnoreCase(estado))
                ? estado.trim().toUpperCase()
                : null;

        return ordenRepository.buscarOrdenesPaginadas(estadoNormalizado, pageable)
                .map(this::mapearProyeccionADto);
    }

    
    
    
    
    
    @Transactional(readOnly = true)
    public Page<OrdenResponseDTO> listarPorUsuario(String identificadorUsuario, Pageable pageable) {
        
    	
    	UserEntity user = buscarUsuarioPorIdentificador(identificadorUsuario);

       
    	
    	return ordenRepository.buscarOrdenesPorUsuarioPaginadas(user.getId(), pageable)
                .map(this::mapearProyeccionADto);
    }

  
    
    
    
    
    @Transactional
    public OrdenResponseDTO devolverSolicitud(Long ordenId, String identificadorUsuario, boolean esAdmin) {
      
    	
    	Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new RuntimeException("La Solicitud con ID: " + ordenId + " no existe."));

       
    	
    	UserEntity usuarioAutenticado = buscarUsuarioPorIdentificador(identificadorUsuario);

        boolean esDuenio = orden.getUsuario() != null
                && orden.getUsuario().getId().equals(usuarioAutenticado.getId());

        if (!esDuenio && !esAdmin) {
            throw new IllegalStateException("No tenés permisos para registrar la devolución de esta solicitud.");
        }

        if (!"APROBADA".equals(orden.getEstado())) {
            throw new IllegalStateException(
                    "Solo se pueden devolver préstamos en estado APROBADA. Estado actual: " + orden.getEstado());
        }

        for (DetalleOrden detalle : orden.getDetalles()) {
            Libro libro = libroRepository.findById(detalle.getLibro().getId())
                    .orElseThrow(() -> new RuntimeException("El libro con ID " + detalle.getLibro().getId() + " no existe."));

            int stockActual = libro.getEjemplares();
            int cantidadDevuelta = detalle.getCantidad() > 0 ? detalle.getCantidad() : 1;
            libro.setEjemplares(stockActual + cantidadDevuelta);
            libroRepository.save(libro);
        }

        orden.setEstado("DEVUELTA");
        orden.setFechaDevolucion(LocalDateTime.now());
        ordenRepository.save(orden);

        OrdenResponseDTO ordenResponse = new OrdenResponseDTO();
        ordenResponse.setId(orden.getId());
        ordenResponse.setEstado(orden.getEstado());
        ordenResponse.setUsuario(orden.getUsuario() != null ? orden.getUsuario().getUsername() : null);
        ordenResponse.setFechaCreacion(orden.getFechaCreacion());
        ordenResponse.setFechaAprobacion(orden.getFechaAprobacion());
        ordenResponse.setFechaVencimiento(orden.getFechaVencimiento());
        ordenResponse.setFechaDevolucion(orden.getFechaDevolucion());

        return ordenResponse;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> obtenerCupoUsuario(String identificadorUsuario) {
       
    	UserEntity usuario = buscarUsuarioPorIdentificador(identificadorUsuario);
      
    	long activos = ordenRepository.contarEjemplaresActivosPorUsuario(
                usuario.getId(),
                List.of("PENDIENTE", "APROBADA")
        );
        long disponibles = Math.max(0L, MAX_RESERVAS_ACTIVAS - activos);

        return Map.of(
                "maximo", MAX_RESERVAS_ACTIVAS,
                "activos", activos,
                "disponibles", disponibles
        );
    }

    @Transactional(readOnly = true)
    public long contarPendientes() {
        return ordenRepository.countByEstado("PENDIENTE");
    }

    private OrdenResponseDTO mapearProyeccionADto(OrdenUsuarioProjection p) {
        OrdenResponseDTO dto = new OrdenResponseDTO();
        dto.setId(p.getOrdenId());
        dto.setEstado(p.getEstado());
        dto.setLibroId(p.getLibroId());
        dto.setTituloLibro(p.getTitulo());
        dto.setUsuario(p.getUsername());
        dto.setFechaCreacion(p.getFechaCreacion());
        dto.setFechaAprobacion(p.getFechaAprobacion());
        dto.setFechaVencimiento(p.getFechaVencimiento());
        dto.setFechaDevolucion(p.getFechaDevolucion());
        return dto;
    }

    private UserEntity buscarUsuarioPorIdentificador(String identificador) {
        return userRepository.findByUsername(identificador)
                .orElseThrow(() -> new RuntimeException("usuario no encontrado"));
    }
}