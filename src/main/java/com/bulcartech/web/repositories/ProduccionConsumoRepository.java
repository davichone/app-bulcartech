package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.produccion.ProduccionConsumo;
import org.springframework.data.jpa.repository.*;

import java.util.*;

public interface ProduccionConsumoRepository extends JpaRepository<ProduccionConsumo, Long> {

    @EntityGraph(attributePaths = {"insumo", "insumo.unidadMedida", "produccionDetalle"})
    List<ProduccionConsumo> findAllByProduccionDetalleIdIn(Collection<Long> ids);
}
