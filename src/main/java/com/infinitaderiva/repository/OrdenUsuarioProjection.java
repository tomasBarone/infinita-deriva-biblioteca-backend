package com.infinitaderiva.repository;

import java.time.LocalDateTime;

public interface OrdenUsuarioProjection {
	
	String getUsername();
    Long getOrdenId();
    String getEstado();
    String getTitulo();
    Long getLibroId();
    LocalDateTime getFechaCreacion();
    LocalDateTime getFechaAprobacion();
    LocalDateTime getFechaVencimiento();
    LocalDateTime getFechaDevolucion();

}
