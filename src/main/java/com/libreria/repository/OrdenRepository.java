package com.libreria.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.libreria.model.Orden;

@Repository
public interface OrdenRepository extends JpaRepository<Orden , Long>{
	
	List<Orden> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
	
	List<Orden> findByEstadoOrderByFechaCreacionAsc(String estado);

	List<Orden> findAllByOrderByFechaCreacionDesc();
	
	@Query("""
	        SELECT COUNT(o) > 0
	        FROM Orden o
	        JOIN o.detalles d
	        WHERE o.usuario.id = :usuarioId
	          AND d.libro.id = :libroId
	          AND o.estado IN :estadosActivos
	        """)
	boolean existeOrdenActivaParaLibro(
	        @Param("usuarioId") Long usuarioId,
	        @Param("libroId") Long libroId,
	        @Param("estadosActivos") List<String> estadosActivos);
	
	@Query(
		    value = """
		            SELECT DISTINCT u.username AS username,
		                   o.id AS ordenId,
		                   o.estado AS estado,
		                   l.titulo AS titulo,
		                   l.id AS libroId
		            FROM usuarios u
		            INNER JOIN orden o ON o.usuario_id = u.id
		            INNER JOIN detalle_orden d ON d.orden_id = o.id
		            INNER JOIN libro l ON l.id = d.libro_id
		            ORDER BY o.id DESC
		            """,
		    nativeQuery = true
		)
		List<OrdenUsuarioProjection> buscarOrdenesConLibros();

}
