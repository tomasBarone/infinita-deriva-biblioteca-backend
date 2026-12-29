package com.infinitaderiva.exception;

//clase que estructura el mensaje con informacion de error
public class ErrorDetalles {
	
	private String mensaje;
	private int codigo;
	
	public ErrorDetalles(String mensaje , int codigo) {
		this.mensaje = mensaje;
		this.codigo = codigo;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public int getCodigo() {
		return codigo;
	}

	public void setCodigo(int codigo) {
		this.codigo = codigo;
	}
	
	

}
