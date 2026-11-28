package com.libreria.dto;

public class OrdenResponseDTO {

	private Long id;
	private String usuario;
	private String estado;
	private String tituloLibro;
	private Long libroId;
	
	
	public OrdenResponseDTO() {
		
	}
	
	public OrdenResponseDTO(Long id, String usuario,String estado, String tituloLibro, Long libroId) {
		
		this.id = id;
		this.usuario = usuario;
		this.estado = estado;
		this.tituloLibro = tituloLibro;
		this.setLibroId(libroId);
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
}
