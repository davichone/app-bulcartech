package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.terceros.Empleado;
import org.springframework.data.jpa.repository.*;

import java.util.List;
import java.util.Optional;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    @EntityGraph(attributePaths = "persona")
    List<Empleado> findAllByActivoTrueOrderByPersonaNombreMostradoAsc();

    Optional<Empleado> findByPersonaId(Long personaId);
}
