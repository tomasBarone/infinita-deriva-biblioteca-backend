package com.infinitaderiva.dto;

import java.time.LocalDateTime;

public class OrdenResponseDTO {

	private Long id;
	private String usuario;
	private String estado;
	private String tituloLibro;
	private Long libroId;
	private LocalDateTime fechaCreacion;
	private LocalDateTime fechaAprobacion;
	private LocalDateTime fechaVencimiento;
	private LocalDateTime fechaDevolucion;

	public OrdenResponseDTO() {

	}

	public OrdenResponseDTO(Long id, String usuario, String estado, String tituloLibro, Long libroId) {
		this.id = id;
		this.usuario = usuario;
		this.estado = estado;
		this.tituloLibro = tituloLibro;
		this.libroId = libroId;
	}

	public OrdenResponseDTO(
			Long id,
			String usuario,
			String estado,
			String tituloLibro,
			Long libroId,
			LocalDateTime fechaCreacion,
			LocalDateTime fechaAprobacion,
			LocalDateTime fechaVencimiento,
			LocalDateTime fechaDevolucion
	) {
		this.id = id;
		this.usuario = usuario;
		this.estado = estado;
		this.tituloLibro = tituloLibro;
		this.libroId = libroId;
		this.fechaCreacion = fechaCreacion;
		this.fechaAprobacion = fechaAprobacion;
		this.fechaVencimiento = fechaVencimiento;
		this.fechaDevolucion = fechaDevolucion;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsuario() {
		return usuario;
	}

	public void setUsuario(String usuario) {
		this.usuario = usuario;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public String getTituloLibro() {
		return tituloLibro;
	}

	public void setTituloLibro(String tituloLibro) {
		this.tituloLibro = tituloLibro;
	}

	public Long getLibroId() {
		return libroId;
	}

	public void setLibroId(Long libroId) {
		this.libroId = libroId;
	}

	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}

	public void setFechaCreacion(LocalDateTime fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}

	public LocalDateTime getFechaAprobacion() {
		return fechaAprobacion;
	}

	public void setFechaAprobacion(LocalDateTime fechaAprobacion) {
		this.fechaAprobacion = fechaAprobacion;
	}

	public LocalDateTime getFechaVencimiento() {
		return fechaVencimiento;
	}

	public void setFechaVencimiento(LocalDateTime fechaVencimiento) {
		this.fechaVencimiento = fechaVencimiento;
	}

	public LocalDateTime getFechaDevolucion() {
		return fechaDevolucion;
	}

	public void setFechaDevolucion(LocalDateTime fechaDevolucion) {
		this.fechaDevolucion = fechaDevolucion;
	}
}