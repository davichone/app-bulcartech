package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.CategoriaGasto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaGastoRepository extends JpaRepository<CategoriaGasto, Long> {

    List<CategoriaGasto> findAllByOrderByNombreAsc();
}
