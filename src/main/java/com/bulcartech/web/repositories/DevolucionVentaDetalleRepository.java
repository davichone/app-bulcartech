package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.DevolucionVentaDetalle;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.*;

public interface DevolucionVentaDetalleRepository extends JpaRepository<DevolucionVentaDetalle, Long> {

    @Query("select coalesce(sum(d.cantidad),0) from DevolucionVentaDetalle d where d.ventaDetalle.id=:id")
    BigDecimal cantidadDevuelta(@Param("id") Long id);

    @EntityGraph(attributePaths = {"producto"})
    List<DevolucionVentaDetalle> findAllByDevolucionVentaIdIn(Collection<Long> ids);
}
