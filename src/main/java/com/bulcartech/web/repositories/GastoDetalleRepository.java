package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.GastoDetalle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface GastoDetalleRepository extends JpaRepository<GastoDetalle, Long> {

    List<GastoDetalle> findAllByGastoIdIn(Collection<Long> gastoIds);

    List<GastoDetalle> findAllByGastoIdOrderByIdAsc(Long gastoId);

    void deleteAllByGastoId(Long gastoId);
}
