package com.bulcartech.web.dao;

import com.bulcartech.web.entities.inventario.KardexInventario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Read-only persistence contract, implemented by the Spring Data repository. */
public interface KardexReadDao {
    Page<KardexInventario> search(String search, Long almacenId, Pageable pageable);
}
