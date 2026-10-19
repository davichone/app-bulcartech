package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.DevolucionCompraDetalle;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.*;

public interface DevolucionCompraDetalleRepository extends JpaRepository<DevolucionCompraDetalle, Long> {


    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<DevolucionCompraDetalle> findAllByDevolucionCompraIdIn(Collection<Long> ids);

    @Query("select coalesce(sum(d.cantidad),0) from DevolucionCompraDetalle d where d.compraDetalle.id=:id")
    BigDecimal cantidadDevuelta(@Param("id") Long compraDetalleId);
}
