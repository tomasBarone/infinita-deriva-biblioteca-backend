package com.libreria.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
public class Libro  extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
    
	@NotBlank(message = "El titulo no puede estar vacio")
	@Column(name = "TITULO")
	private String titulo;
	
	@NotBlank(message = "El autor es obligatorio")
	@Column(name = "AUTOR")
	private String autor;
	
	@Column(unique = true, name = "ISBN")
	private String isbn;
	
	@Min(value= 0, message = "No puedes tener ejemplares negativos")
	@Column(name = "EJEMPLARES")
	private int ejemplares;
	
	
	@Column(name = "imagen_nombre", length = 255)
    private String imagenNombre;
	
	
	
	@Min(value = 1450, message = "El año debe ser posterior a la invencion de la imprenta")
	@Column(name = "ANIO_PUBLICACION")
	private int anioPublicacion;
	
	@Column(name = "PRECIO",nullable=true)
    private BigDecimal precio;
	
	@Version 
    @Column(name = "VERSION")
    private Long version;
	
	@Column(length = 1000)
    private String sinopsis;
	
	@ManyToOne
	@JoinColumn(name = "corriente_id")
	private CorrienteLiteraria corriente;
	
	@ManyToOne
	@JoinColumn(name = "subgenero_id")
	private Subgenero subgenero;
	
	
	
	
	
	public void reducirEjemplares(int cantidad) {
        if (this.ejemplares < cantidad) {
            throw new RuntimeException("Ejemplares insuficientes para el libro: " + this.titulo);
        }
        this.ejemplares -= cantidad;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public int getEjemplares() {
		return ejemplares;
	}

	public void setEjemplares(int ejemplares) {
		this.ejemplares = ejemplares;
	}

	public int getAnioPublicacion() {
		return anioPublicacion;
	}

	public void setAnioPublicacion(int anioPublicacion) {
		this.anioPublicacion = anioPublicacion;
	}

	
	

	
	public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
	
    
    
	
    public CorrienteLiteraria getCorriente() {
		return corriente;
	}

	public void setCorriente(CorrienteLiteraria corriente) {
		this.corriente = corriente;
	}

	public Subgenero getSubgenero() {
		return subgenero;
	}

	public void setSubgenero(Subgenero subgenero) {
		this.subgenero = subgenero;
	}
	
	
	

	public String getSinopsis() {
		return sinopsis;
	}

	public void setSinopsis(String sinopsis) {
		this.sinopsis = sinopsis;
	}
	
	
	

	public String getImagenNombre() {
		return imagenNombre;
	}

	public void setImagenNombre(String imagenNombre) {
		this.imagenNombre = imagenNombre;
	}

	@Override
    public String toString() {
        return "Libro [id=" + id + ", titulo=" + titulo + ", autor=" + autor + ", isbn=" + isbn + ", ejemplares="
                + ejemplares + ", anioPublicacion=" + anioPublicacion + ", precio=" + precio + "]";
    }
	
	
	
	
	
}
