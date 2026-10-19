package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.AjusteInventario;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface AjusteInventarioRepository extends JpaRepository<AjusteInventario, Long> {

    @EntityGraph(attributePaths = {"almacen", "usuario"})
    Page<AjusteInventario> findAll(Pageable pageable);
}
