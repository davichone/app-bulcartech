package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.CuentaFinanciera;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

public interface CuentaFinancieraRepository extends JpaRepository<CuentaFinanciera, Long> {

    List<CuentaFinanciera> findAllByActivoTrueOrderByNombreAsc();

    Optional<CuentaFinanciera> findFirstByNombreIgnoreCaseAndBancoIgnoreCaseAndMonedaIgnoreCase(
            String nombre, String banco, String moneda);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CuentaFinanciera c where c.id = :id")
    Optional<CuentaFinanciera> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CuentaFinanciera c where c.id in :ids order by c.id")
    List<CuentaFinanciera> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);
}
