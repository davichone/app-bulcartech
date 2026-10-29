package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.Producto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    @EntityGraph(attributePaths = {"categoria", "unidadMedida"})
    Optional<Producto> findById(Long id);

    @EntityGraph(attributePaths = {"categoria", "unidadMedida"})
    @Query("""
            select p from Producto p left join p.categoria c
            where :search = ''
               or lower(p.codigo) like lower(concat('%', :search, '%'))
               or lower(p.nombre) like lower(concat('%', :search, '%'))
               or lower(coalesce(c.nombre, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(c.tipo, '')) like lower(concat('%', :search, '%'))
            order by p.nombre
            """)
    List<Producto> search(@Param("search") String search);

    @EntityGraph(attributePaths = {"categoria", "unidadMedida"})
    List<Producto> findAllByActivoTrueOrderByNombreAsc();

    @EntityGraph(attributePaths = {"categoria", "unidadMedida"})
    List<Producto> findAllByActivoTrueAndCategoriaTipoOrderByNombreAsc(String tipo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> findByIdForUpdate(@Param("id") Long id);
}
