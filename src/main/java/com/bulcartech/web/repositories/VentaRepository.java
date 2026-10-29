package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.Venta;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.time.LocalDate;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    @EntityGraph(attributePaths = {"cliente", "cliente.persona", "almacen", "vendedor", "vendedor.persona", "usuario"})
    @Query("""
            select v from Venta v
            where (:almacenId is null or v.almacen.id = :almacenId)
              and (:tipoVenta is null or v.tipoVenta = :tipoVenta)
              and (:desde is null or v.fecha >= :desde)
              and (:hasta is null or v.fecha <= :hasta)
            """)
    Page<Venta> buscar(@Param("almacenId") Long almacenId, @Param("tipoVenta") String tipoVenta,
                       @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta, Pageable pageable);

    @EntityGraph(attributePaths = {
            "cliente", "cliente.persona", "almacen",
            "vendedor", "vendedor.persona", "usuario"
    })
    Page<Venta> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "cliente", "cliente.persona", "almacen",
            "vendedor", "vendedor.persona", "usuario"
    })
    @Query("select v from Venta v where v.id = :id")
    Optional<Venta> findWithRelationsById(@Param("id") Long id);

    @EntityGraph(attributePaths = {
            "cliente", "cliente.persona", "almacen", "almacen.empresa",
            "vendedor", "vendedor.persona", "usuario"
    })
    @Query("select v from Venta v where v.id = :id")
    Optional<Venta> findForReceiptById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Venta v where v.id = :id")
    Optional<Venta> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select (count(v) > 0) from Venta v
            where lower(coalesce(v.tipoDocumento, '')) = lower(coalesce(:tipo, ''))
              and lower(coalesce(v.serieDocumento, '')) = lower(coalesce(:serie, ''))
              and lower(v.numeroDocumento) = lower(:numero)
              and (:excludeId is null or v.id <> :excludeId)
            """)
    boolean existsDocumento(@Param("tipo") String tipo, @Param("serie") String serie,
                            @Param("numero") String numero, @Param("excludeId") Long excludeId);
}
