package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.DevolucionCompra;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface DevolucionCompraRepository extends JpaRepository<DevolucionCompra, Long> {

    @Override
    @EntityGraph(attributePaths = {"compra", "compra.proveedor", "compra.proveedor.persona", "almacen", "usuario"})
    Page<DevolucionCompra> findAll(Pageable pageable);
}
