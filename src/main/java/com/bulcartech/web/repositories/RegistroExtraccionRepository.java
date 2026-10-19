package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.extraccion.RegistroExtraccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RegistroExtraccionRepository extends JpaRepository<RegistroExtraccion, Long> {

    @EntityGraph(attributePaths = {"cantera", "almacenDestino", "operador", "operador.persona", "maquina", "usuario"})
    @Query("select r from RegistroExtraccion r where (:desde is null or r.fecha >= :desde) "
            + "and (:hasta is null or r.fecha <= :hasta) "
            + "and (:canteraId is null or r.cantera.id = :canteraId) "
            + "and (:almacenId is null or r.almacenDestino.id = :almacenId) "
            + "and (:productoId is null or exists (select d.id from ExtraccionDetalle d "
            + "where d.registro = r and d.producto.id = :productoId))")
    Page<RegistroExtraccion> search(@Param("desde") LocalDate desde,
                                    @Param("hasta") LocalDate hasta,
                                    @Param("canteraId") Long canteraId,
                                    @Param("almacenId") Long almacenId,
                                    @Param("productoId") Long productoId,
                                    Pageable pageable);

    @Query("""
            select count(distinct r.id), count(distinct p.id), count(distinct r.cantera.id),
                   coalesce(sum(case when upper(u.codigo) = 'M3' then d.cantidadExtraida else 0 end), 0)
            from ExtraccionDetalle d join d.registro r join d.producto p join p.unidadMedida u
            where r.fecha >= :desde and r.fecha <= :hasta
              and (:canteraId is null or r.cantera.id = :canteraId)
              and (:almacenId is null or r.almacenDestino.id = :almacenId)
              and (:productoId is null or p.id = :productoId)
            """)
    List<Object[]> resumen(@Param("desde") LocalDate desde,
                           @Param("hasta") LocalDate hasta,
                           @Param("canteraId") Long canteraId,
                           @Param("almacenId") Long almacenId,
                           @Param("productoId") Long productoId);
}
