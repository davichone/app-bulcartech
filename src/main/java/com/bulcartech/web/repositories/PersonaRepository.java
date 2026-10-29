package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.terceros.Persona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByTipoDocumentoIgnoreCaseAndNumeroDocumentoIgnoreCase(
            String tipoDocumento, String numeroDocumento);
}
