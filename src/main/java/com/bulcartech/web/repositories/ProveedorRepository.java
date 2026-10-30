package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.terceros.Proveedor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Proveedor p where p.id=:id")
    Optional<Proveedor> findByIdForUpdate(@Param("id") Long id);

    boolean existsByPersonaId(Long personaId);

    @EntityGraph(attributePaths = "persona")
    Optional<Proveedor> findById(Long id);

    @EntityGraph(attributePaths = "persona")
    @Query("""
            select p from Proveedor p join p.persona persona
            where :search = ''
               or lower(persona.nombreMostrado) like lower(concat('%', :search, '%'))
               or lower(coalesce(persona.razonSocial, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(persona.numeroDocumento, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(p.categoria, '')) like lower(concat('%', :search, '%'))
            order by persona.nombreMostrado
            """)
    List<Proveedor> search(@Param("search") String search);
}
