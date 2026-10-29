package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.DevolucionVenta;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface DevolucionVentaRepository extends JpaRepository<DevolucionVenta, Long> {

    @EntityGraph(attributePaths = {"venta", "venta.cliente", "venta.cliente.persona", "almacen", "cuentaFinanciera", "usuario"})
    Page<DevolucionVenta> findAll(Pageable pageable);
}
