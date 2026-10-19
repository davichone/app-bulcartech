package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Long> {

    List<CategoriaProducto> findAllByOrderByNombreAsc();
}
