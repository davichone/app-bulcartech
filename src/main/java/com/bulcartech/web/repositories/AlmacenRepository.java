package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.general.Almacen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlmacenRepository extends JpaRepository<Almacen, Long> {

    List<Almacen> findAllByActivoTrueOrderByNombreAsc();
}
