package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.MovimientoCajaBanco;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface MovimientoCajaBancoRepository extends JpaRepository<MovimientoCajaBanco, Long> {

    interface TotalesMovimiento {
        BigDecimal getTotalIngresos();

        BigDecimal getTotalEgresos();
    }

    @EntityGraph(attributePaths = {"cuentaFinanciera", "almacen", "registradoPor", "movimientoReversion"})
    @Query("""
            select m from MovimientoCajaBanco m
            where (:cuentaId is null or m.cuentaFinanciera.id = :cuentaId)
              and (:almacenId is null or m.almacen.id = :almacenId)
              and (:tipo is null or m.tipoMovimiento = :tipo)
              and (:desde is null or m.fecha >= :desde)
              and (:hasta is null or m.fecha <= :hasta)
              and lower(coalesce(m.concepto, '')) like lower(concat('%', :texto, '%'))
            """)
    Page<MovimientoCajaBanco> buscar(@Param("cuentaId") Long cuentaId,
                                     @Param("almacenId") Long almacenId, @Param("tipo") String tipo,
                                     @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta,
                                     @Param("texto") String texto, Pageable pageable);

    @Query("""
            select coalesce(sum(case when m.tipoMovimiento='ingreso' then m.monto else 0 end),0) as totalIngresos,
                   coalesce(sum(case when m.tipoMovimiento='egreso' then m.monto else 0 end),0) as totalEgresos
            from MovimientoCajaBanco m
            where (:cuentaId is null or m.cuentaFinanciera.id = :cuentaId)
              and (:almacenId is null or m.almacen.id = :almacenId)
              and (:tipo is null or m.tipoMovimiento = :tipo)
              and (:desde is null or m.fecha >= :desde)
              and (:hasta is null or m.fecha <= :hasta)
              and lower(coalesce(m.concepto, '')) like lower(concat('%', :texto, '%'))
            """)
    TotalesMovimiento totales(@Param("cuentaId") Long cuentaId, @Param("almacenId") Long almacenId,
                              @Param("tipo") String tipo, @Param("desde") LocalDate desde,
                              @Param("hasta") LocalDate hasta, @Param("texto") String texto);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from MovimientoCajaBanco m join fetch m.cuentaFinanciera where m.id = :id")
    Optional<MovimientoCajaBanco> findByIdForUpdate(@Param("id") Long id);

    boolean existsByMovimientoReversionId(Long movimientoId);
}
