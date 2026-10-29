package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.produccion.ProduccionDetalle;
import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface ProduccionDetalleRepository extends JpaRepository<ProduccionDetalle, Long> {

    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<ProduccionDetalle> findAllByRegistroIdIn(Collection<Long> ids);
}
