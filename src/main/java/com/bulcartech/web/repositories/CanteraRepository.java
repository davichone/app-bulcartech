package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.general.Cantera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CanteraRepository extends JpaRepository<Cantera, Long> {

    List<Cantera> findAllByActivoTrueOrderByNombreAsc();
}
