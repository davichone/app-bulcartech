package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.CompraDetalle;
import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface CompraDetalleRepository extends JpaRepository<CompraDetalle, Long> {

    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<CompraDetalle> findAllByCompraIdIn(Collection<Long> ids);

    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<CompraDetalle> findAllByCompraIdOrderByProductoIdAsc(Long id);
}
