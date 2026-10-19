package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.general.UnidadMedida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnidadMedidaRepository extends JpaRepository<UnidadMedida, Long> {

    List<UnidadMedida> findAllByOrderByNombreAsc();
}
