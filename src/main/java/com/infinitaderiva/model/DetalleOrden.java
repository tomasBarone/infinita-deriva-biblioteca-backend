package com.infinitaderiva.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "DETALLE_ORDEN")
public class DetalleOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "libro_id")
    private Libro libro;

    @Column(name = "CANTIDAD")
    private Integer cantidad;
    
    @Column(name = "PRECIO_UNITARIO", precision = 19, scale = 2,nullable=true)
    private BigDecimal precioUnitario;
    
    @Column(name = "SUBTOTAL", precision = 19, scale = 2, nullable=true)
    private BigDecimal subtotal;
    
    public DetalleOrden() {
    	
    }
    
    public DetalleOrden(Libro libro, Integer cantidad) {
        this.libro = libro;
        this.cantidad = cantidad;
        this.precioUnitario = (libro != null && libro.getPrecio() != null)
                ? libro.getPrecio()
                : BigDecimal.ZERO;
        this.subtotal = this.precioUnitario.multiply(BigDecimal.valueOf(cantidad != null ? cantidad : 0));
    }


	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Libro getLibro() {
		return libro;
	}

	public void setLibro(Libro libro) {
		this.libro = libro;
	}

	public Integer getCantidad() {
		return cantidad;
	}

	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
	}

	public BigDecimal getPrecioUnitario() {
		return precioUnitario;
	}

	public void setPrecioUnitario(BigDecimal precioUnitario) {
		this.precioUnitario = precioUnitario;
	}

	public BigDecimal getSubtotal() {
		return subtotal;
	}

	public void setSubtotal(BigDecimal subtotal) {
		this.subtotal = subtotal;
	}
    
    
    
}