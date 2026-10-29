package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.inventario.KardexInventario;
import com.bulcartech.web.dao.KardexReadDao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KardexInventarioRepository extends JpaRepository<KardexInventario, Long>, KardexReadDao {
    @EntityGraph(attributePaths = {"almacen", "producto", "producto.unidadMedida", "tipoMovimiento", "usuario"})
    @Query("""
            select k from KardexInventario k
            left join k.usuario u
            where (:almacenId is null or k.almacen.id = :almacenId)
              and (:search = ''
                or lower(k.producto.codigo) like lower(concat('%', :search, '%'))
                or lower(k.producto.nombre) like lower(concat('%', :search, '%'))
                or lower(coalesce(k.documentoReferencia, '')) like lower(concat('%', :search, '%'))
                or lower(k.origenTabla) like lower(concat('%', :search, '%'))
                or lower(coalesce(u.username, '')) like lower(concat('%', :search, '%')))
            """)
    Page<KardexInventario> search(@Param("search") String search,
                                  @Param("almacenId") Long almacenId,
                                  Pageable pageable);
}
