package com.infinitaderiva.controller;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.infinitaderiva.dto.DetalleOrdenRequest;
import com.infinitaderiva.dto.OrdenResponseDTO;
import com.infinitaderiva.dto.UserRequestDTO;
import com.infinitaderiva.dto.UserResponseDTO;
import com.infinitaderiva.model.Orden;
import com.infinitaderiva.model.UserEntity;
import com.infinitaderiva.service.OrdenService;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }
    
    
    @GetMapping("/todas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OrdenResponseDTO>> todasLasOrdenes(@RequestParam(required = false) String estado,@PageableDefault(size = 10) Pageable pageable) {

        return ResponseEntity.ok(ordenService.listarTodas(estado, pageable));
    }

    
    @GetMapping("/cupo")
    public ResponseEntity<Map<String,Object>> obtenerCupo(Authentication authentication) {
        return ResponseEntity.ok(ordenService.obtenerCupoUsuario(authentication.getName()));
    }
    
    
    @GetMapping("/ordenes-usuario")
    public ResponseEntity<Page<OrdenResponseDTO>> obtenerOrdenesUsuario( Authentication authentication,@PageableDefault(size = 10) Pageable pageable) {

        String identificadorUsuario = authentication.getName();
        return ResponseEntity.ok(ordenService.listarPorUsuario(identificadorUsuario, pageable));
    }

    @GetMapping("/pendientes/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> contarPendientes() {
        return ResponseEntity.ok(ordenService.contarPendientes());
    }

    
    
    
    @PostMapping
    public ResponseEntity<Orden> crearOrden(@RequestBody List<DetalleOrdenRequest> items,Authentication authentication) {
        String identificadorUsuario = authentication.getName();
        Orden nuevaOrden = ordenService.crearSolicitud(items, identificadorUsuario);
        return ResponseEntity.ok(nuevaOrden);
    }

    
    
    
    @PatchMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrdenResponseDTO> aprobarSolicitud(@PathVariable Long id,Authentication authentication) {
        String identificadorUsuario = authentication.getName();
        return ResponseEntity.ok(ordenService.aprobarSolicitud(id, identificadorUsuario));
    }
    
    
    
    
    @PatchMapping("/{id}/rechazar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrdenResponseDTO> rechazarSolicitud(@PathVariable Long id,Authentication authentication) {
        String identificadorUsuario = authentication.getName();
        return ResponseEntity.ok(ordenService.rechazarOrden(id, identificadorUsuario));
    }
    
    
    @PatchMapping("/{id}/devolver")
    public ResponseEntity<OrdenResponseDTO> devolverSolicitud( @PathVariable Long id, Authentication authentication) {

     String identificadorUsuario = authentication.getName();
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return ResponseEntity.ok(ordenService.devolverSolicitud(id, identificadorUsuario, esAdmin));
    }
    
    
    
}