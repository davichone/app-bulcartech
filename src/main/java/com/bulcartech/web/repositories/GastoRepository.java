package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.finanzas.Gasto;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GastoRepository extends JpaRepository<Gasto, Long> {

    @EntityGraph(attributePaths = {
            "categoriaGasto", "registradoPor", "registradoPor.persona",
            "usuario", "proveedor", "proveedor.persona", "almacen"
    })
    Page<Gasto> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
            "categoriaGasto", "registradoPor", "registradoPor.persona",
            "usuario", "proveedor", "proveedor.persona", "almacen"
    })
    @Query("select g from Gasto g where g.id = :id")
    Optional<Gasto> findWithRelationsById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Gasto g where g.id = :id")
    Optional<Gasto> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select (count(g) > 0) from Gasto g
            where coalesce(g.proveedor.id, -1) = :proveedorId
              and lower(coalesce(g.tipoDocumento, '')) = lower(:tipoDocumento)
              and lower(g.numeroDocumento) = lower(:numeroDocumento)
              and g.id <> :excludeId
            """)
    boolean existsDocumento(@Param("proveedorId") Long proveedorId,
                            @Param("tipoDocumento") String tipoDocumento,
                            @Param("numeroDocumento") String numeroDocumento,
                            @Param("excludeId") Long excludeId);
}
