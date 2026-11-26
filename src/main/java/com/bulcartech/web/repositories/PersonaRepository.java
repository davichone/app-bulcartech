package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.terceros.Persona;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    Optional<Persona> findByTipoDocumentoIgnoreCaseAndNumeroDocumentoIgnoreCase(
            String tipoDocumento, String numeroDocumento);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Persona> findOneByTipoDocumentoIgnoreCaseAndNumeroDocumento(
            String tipoDocumento, String numeroDocumento);
}
