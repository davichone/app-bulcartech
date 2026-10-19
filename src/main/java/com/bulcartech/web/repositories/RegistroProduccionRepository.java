package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.produccion.RegistroProduccion;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface RegistroProduccionRepository extends JpaRepository<RegistroProduccion, Long> {

    @EntityGraph(attributePaths = {"almacen", "responsable", "responsable.persona", "usuario"})
    @Query("""
            select r from RegistroProduccion r where (:productoId is null or exists(select d.id from ProduccionDetalle d where d.registro=r and d.producto.id=:productoId)) and (:desde is null or r.fecha>=:desde) and (:hasta is null or r.fecha<=:hasta)""")
    Page<RegistroProduccion> buscar(@Param("productoId") Long productoId, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta, Pageable pageable);

    @Query("""
            select coalesce(sum(d.cantidadBuena),0),coalesce(sum(d.cantidadRechazada),0),coalesce(sum(r.horas),0) from RegistroProduccion r join ProduccionDetalle d on d.registro=r where (:productoId is null or d.producto.id=:productoId) and r.fecha>=:desde and r.fecha<=:hasta""")
    List<Object[]> resumen(@Param("productoId") Long productoId, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}
