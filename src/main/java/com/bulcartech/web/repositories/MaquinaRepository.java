package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.maquinaria.Maquina;
import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface MaquinaRepository extends JpaRepository<Maquina, Long> {

    @EntityGraph(attributePaths = "tipoMaquina")
    List<Maquina> findAllByActivoTrueOrderByCodigoAsc();
}
