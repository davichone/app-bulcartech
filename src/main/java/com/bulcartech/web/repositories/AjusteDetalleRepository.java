package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.AjusteDetalle;
import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface AjusteDetalleRepository extends JpaRepository<AjusteDetalle, Long> {

    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<AjusteDetalle> findAllByAjusteIdIn(Collection<Long> ids);
}

// xd
// xdxd