package com.infinitaderiva.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.infinitaderiva.model.Orden;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {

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
                    SELECT u.username AS username,
                           o.id AS ordenId,
                           o.estado AS estado,
                           l.titulo AS titulo,
                           l.id AS libroId,
                           o.fechaCreacion AS fechaCreacion,
                           o.fechaAprobacion AS fechaAprobacion,
                           o.fechaVencimiento AS fechaVencimiento,
                           o.fechaDevolucion AS fechaDevolucion
                    FROM Orden o
                    JOIN o.usuario u
                    JOIN o.detalles d
                    JOIN d.libro l
                    WHERE (:estado IS NULL OR :estado = '' OR o.estado = :estado)
                    ORDER BY o.id DESC
                    """,
            countQuery = """
                    SELECT COUNT(o.id)
                    FROM Orden o
                    JOIN o.detalles d
                    WHERE (:estado IS NULL OR :estado = '' OR o.estado = :estado)
                    """
    )
    Page<OrdenUsuarioProjection> buscarOrdenesPaginadas(
            @Param("estado") String estado,
            Pageable pageable);

    @Query(
            value = """
                    SELECT u.username AS username,
                           o.id AS ordenId,
                           o.estado AS estado,
                           l.titulo AS titulo,
                           l.id AS libroId,
                           o.fechaCreacion AS fechaCreacion,
                           o.fechaAprobacion AS fechaAprobacion,
                           o.fechaVencimiento AS fechaVencimiento,
                           o.fechaDevolucion AS fechaDevolucion
                    FROM Orden o
                    JOIN o.usuario u
                    JOIN o.detalles d
                    JOIN d.libro l
                    WHERE u.id = :usuarioId
                    ORDER BY o.id DESC
                    """,
            countQuery = """
                    SELECT COUNT(o.id)
                    FROM Orden o
                    JOIN o.detalles d
                    WHERE o.usuario.id = :usuarioId
                    """
    )
    Page<OrdenUsuarioProjection> buscarOrdenesPorUsuarioPaginadas(
            @Param("usuarioId") Long usuarioId,
            Pageable pageable);

    long countByEstado(String estado);

    @Query("""
            SELECT COALESCE(SUM(d.cantidad), 0)
            FROM Orden o
            JOIN o.detalles d
            WHERE o.usuario.id = :usuarioId
              AND o.estado IN :estadosActivos
            """)
    long contarEjemplaresActivosPorUsuario(
            @Param("usuarioId") Long usuarioId,
            @Param("estadosActivos") List<String> estadosActivos);
}
