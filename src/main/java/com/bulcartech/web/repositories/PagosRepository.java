package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.Pagos;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Collection;
import java.util.Optional;

public interface PagosRepository extends JpaRepository<Pagos, Long>, PagosRepositoryCustom {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pagos p join fetch p.venta where p.externalReference = :reference")
    Optional<Pagos> findByExternalReferenceForUpdate(@Param("reference") String reference);

    Optional<Pagos> findFirstByVentaIdAndStatusMpInOrderByCreatedAtDesc(Long ventaId, List<String> statuses);

    Optional<Pagos> findFirstByVentaIdOrderByCreatedAtDesc(Long ventaId);

    boolean existsByVentaId(Long ventaId);

    List<Pagos> findAllByVentaIdInOrderByCreatedAtDesc(Collection<Long> ventaIds);
}
