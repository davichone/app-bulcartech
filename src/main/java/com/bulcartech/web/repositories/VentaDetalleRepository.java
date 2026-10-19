package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.VentaDetalle;
import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface VentaDetalleRepository extends JpaRepository<VentaDetalle, Long> {

    @EntityGraph(attributePaths = {"producto", "producto.categoria", "producto.unidadMedida"})
    List<VentaDetalle> findAllByVentaIdIn(Collection<Long> ventaIds);

    @EntityGraph(attributePaths = {"producto", "producto.categoria", "producto.unidadMedida"})
    List<VentaDetalle> findAllByVentaIdOrderByProductoNombreAsc(Long ventaId);

    void deleteAllByVentaId(Long ventaId);
}
