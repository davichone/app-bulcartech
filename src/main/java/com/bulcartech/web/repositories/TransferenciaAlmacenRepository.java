package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.TransferenciaAlmacen;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransferenciaAlmacenRepository extends JpaRepository<TransferenciaAlmacen, Long> {

    @EntityGraph(attributePaths = {"almacenOrigen", "almacenDestino", "usuario"})
    @Query("""
            select t from TransferenciaAlmacen t
            where (:estado = '' or t.estado = :estado)
              and (:almacenId is null or t.almacenOrigen.id = :almacenId or t.almacenDestino.id = :almacenId)
            """)
    Page<TransferenciaAlmacen> search(@Param("estado") String estado,
                                      @Param("almacenId") Long almacenId,
                                      Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TransferenciaAlmacen t where t.id = :id")
    Optional<TransferenciaAlmacen> findByIdForUpdate(@Param("id") Long id);
}
