package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.terceros.Cliente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByPersonaId(Long personaId);

    boolean existsByCodigoClienteIgnoreCase(String codigoCliente);

    boolean existsByCodigoClienteIgnoreCaseAndIdNot(String codigoCliente, Long id);

    @EntityGraph(attributePaths = "persona")
    Optional<Cliente> findById(Long id);

    @EntityGraph(attributePaths = "persona")
    @Query("""
            select c from Cliente c join c.persona p
            where :search = ''
               or lower(p.nombreMostrado) like lower(concat('%', :search, '%'))
               or lower(coalesce(p.razonSocial, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(p.numeroDocumento, '')) like lower(concat('%', :search, '%'))
               or lower(coalesce(c.codigoCliente, '')) like lower(concat('%', :search, '%'))
            order by p.nombreMostrado
            """)
    List<Cliente> search(@Param("search") String search);
}
