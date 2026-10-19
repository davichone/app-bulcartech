package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.TipoMovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TipoMovimientoInventarioRepository extends JpaRepository<TipoMovimientoInventario, Long> {

    Optional<TipoMovimientoInventario> findByCodigoIgnoreCase(String codigo);
}
