package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.Compra;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.time.LocalDate;

public interface CompraRepository extends JpaRepository<Compra, Long> {
    @Query("""
        select (count(c)>0) from Compra c where c.proveedor.id=:proveedorId
        and upper(trim(coalesce(c.tipoDocumento,'')))=:tipo
        and upper(trim(coalesce(c.serieDocumento,'')))=:serie
        and trim(coalesce(c.numeroDocumento,''))=:numero
        """)
    boolean existsDocumento(@Param("proveedorId") Long proveedorId, @Param("tipo") String tipo,
                            @Param("serie") String serie, @Param("numero") String numero);

    @EntityGraph(attributePaths = {"proveedor", "proveedor.persona", "almacenDestino", "comprador", "comprador.persona", "usuario"})
    Page<Compra> findAll(Pageable p);

    @EntityGraph(attributePaths = {"proveedor", "proveedor.persona", "almacenDestino", "comprador", "comprador.persona", "usuario"})
    @Query("""
            select c from Compra c where (:almacenId is null or c.almacenDestino.id=:almacenId) and (:tipoProducto is null or exists(select d.id from CompraDetalle d where d.compra=c and d.producto.categoria.tipo=:tipoProducto)) and (:desde is null or c.fecha>=:desde) and (:hasta is null or c.fecha<=:hasta)
            """)
    Page<Compra> buscar(@Param("almacenId") Long almacenId, @Param("tipoProducto") String tipoProducto, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compra c where c.id=:id")
    Optional<Compra> findByIdForUpdate(@Param("id") Long id);
}
