package com.libreria.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.libreria.dto.DetalleOrdenRequest;
import com.libreria.dto.OrdenResponseDTO;
import com.libreria.event.LibroReservadoEvent;
import com.libreria.event.OrdenCreadaEvent;
import com.libreria.model.DetalleOrden;
import com.libreria.model.Libro;
import com.libreria.model.Orden;
import com.libreria.model.UserEntity;
import com.libreria.repository.LibroRepository;
import com.libreria.repository.OrdenRepository;
import com.libreria.repository.OrdenUsuarioProjection;
import com.libreria.repository.UserRepository;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final LibroRepository libroRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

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

        for (DetalleOrdenRequest item : items) {
            if (ordenRepository.existeOrdenActivaParaLibro(usuario.getId(), item.getLibroId(), estadosActivos)) {
                throw new IllegalStateException(
                        "Ya tenés una solicitud o reserva activa para el libro con ID: " + item.getLibroId());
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
        orden.setEstado("APROBADA");
        ordenRepository.save(orden);

        OrdenResponseDTO ordenResponse = new OrdenResponseDTO();
        ordenResponse.setId(orden.getId());
        ordenResponse.setEstado(orden.getEstado());
        ordenResponse.setUsuario(orden.getUsuario().getUsername());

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

        return ordenResponse;
    }

    
    
    
    
    
    
    
    
    
    @Transactional(readOnly = true)
    public List<OrdenResponseDTO> listarPorUsuario( String identificadorUsuario) {
    	
    	UserEntity user = userRepository.findByUsername(identificadorUsuario).orElseThrow(() -> new RuntimeException("No se encontro el usuario"));
    	
    	List<Orden> ordenesUsuario = ordenRepository.findByUsuarioIdOrderByFechaCreacionDesc(user.getId());
    	List<OrdenUsuarioProjection> proyecciones = ordenRepository.buscarOrdenesConLibros();
    	List<OrdenResponseDTO> ordenesUsuarioDTO = new ArrayList<>();
    	
    	for (int i = 0; i < ordenesUsuario.size(); i++) {
            Orden ordenActual = ordenesUsuario.get(i);

            OrdenResponseDTO dto = new OrdenResponseDTO();
            dto.setId(ordenActual.getId());
            dto.setEstado(ordenActual.getEstado());
            dto.setUsuario(ordenActual.getUsuario().getUsername());

            for (OrdenUsuarioProjection p : proyecciones) {
                if (p.getOrdenId().equals(ordenActual.getId())) {
                    dto.setLibroId(p.getLibroId());
                    dto.setTituloLibro(p.getTitulo());
                    break;
                }
            }

            ordenesUsuarioDTO.add(dto);
        }

        return ordenesUsuarioDTO;
    }

    @Transactional(readOnly = true)
    public List<OrdenResponseDTO> listarTodas() {
      
    	
    	List<Orden> ordenes = ordenRepository.findAllByOrderByFechaCreacionDesc();
        List<OrdenUsuarioProjection> proyecciones = ordenRepository.buscarOrdenesConLibros();
        List<OrdenResponseDTO> ordenesResponse = new ArrayList<>();

        for (Orden o : ordenes) {
           
        	for (OrdenUsuarioProjection p : proyecciones) {
                
            	if (p.getOrdenId() != null && p.getOrdenId().equals(o.getId()) && p.getLibroId() != null) {
                   
                	OrdenResponseDTO ordenResponse = new OrdenResponseDTO();
                    ordenResponse.setId(o.getId());
                    ordenResponse.setEstado(o.getEstado());
                    ordenResponse.setLibroId(p.getLibroId());
                    ordenResponse.setTituloLibro(p.getTitulo());
                    ordenResponse.setUsuario(p.getUsername());
                    ordenesResponse.add(ordenResponse);
                    break;
                }
             }
         }

        return ordenesResponse;
    }

    private UserEntity buscarUsuarioPorIdentificador(String identificador) {
        return userRepository.findByUsername(identificador).orElseThrow(()-> new RuntimeException("usuario no encontrado"));
    }
}