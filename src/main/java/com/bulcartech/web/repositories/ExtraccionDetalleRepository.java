package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.extraccion.ExtraccionDetalle;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExtraccionDetalleRepository extends JpaRepository<ExtraccionDetalle, Long> {

    @EntityGraph(attributePaths = {"registro", "producto", "producto.unidadMedida"})
    List<ExtraccionDetalle> findAllByRegistroIdInOrderByIdAsc(List<Long> registroIds);
}
