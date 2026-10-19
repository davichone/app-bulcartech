package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.TransferenciaDetalle;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface TransferenciaDetalleRepository extends JpaRepository<TransferenciaDetalle, Long> {

    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<TransferenciaDetalle> findAllByTransferenciaIdInOrderByProductoIdAsc(Collection<Long> transferenciaIds);

    @EntityGraph(attributePaths = {"producto", "producto.unidadMedida"})
    List<TransferenciaDetalle> findAllByTransferenciaIdOrderByProductoIdAsc(Long transferenciaId);
}
