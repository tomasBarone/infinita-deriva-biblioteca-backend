package com.infinitaderiva.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "generos_literarios")
public class GeneroLiterario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String nombre;
	private String descripcion;
	
	@OneToMany(mappedBy = "genero" , cascade = CascadeType.ALL)
	private List <Subgenero> subgeneros;
	
	public GeneroLiterario(){
		
	}

	public GeneroLiterario( String nombre, String descripcion) {
		super();
		
		this.nombre = nombre;
		this.descripcion = descripcion;
		
	}
	
	
	public void addSubgenero(Subgenero subgenero) {
	    this.subgeneros.add(subgenero);
	    subgenero.setGenero(this);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public List<Subgenero> getSubgeneros() {
		return subgeneros;
	}

	public void setSubgeneros(List<Subgenero> subgeneros) {
		this.subgeneros = subgeneros;
	}

	@Override
	public String toString() {
		return "GeneroLiterario [id=" + id + ", nombre=" + nombre + ", descripcion=" + descripcion + ", subgeneros="
				+ subgeneros + "]";
	}
	
	
	
	
}
