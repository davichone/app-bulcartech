package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.terceros.Empleado;
import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    @EntityGraph(attributePaths = "persona")
    List<Empleado> findAllByActivoTrueOrderByPersonaNombreMostradoAsc();
}
