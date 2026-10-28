package com.bulcartech.web.services.terceros;

import com.bulcartech.web.dto.terceros.PersonaForm;
import com.bulcartech.web.entities.terceros.Persona;
import com.bulcartech.web.repositories.PersonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PersonaService {

    private final PersonaRepository personaRepository;

    public Persona resolveAndUpdate(PersonaForm form) {
        String tipoDocumento = normalize(form.getTipoDocumento());
        String numeroDocumento = normalize(form.getNumeroDocumento());

        Persona byDocument = personaRepository
                .findByTipoDocumentoIgnoreCaseAndNumeroDocumentoIgnoreCase(tipoDocumento, numeroDocumento)
                .orElse(null);

        Persona persona;
        if (form.getPersonaId() != null) {
            persona = personaRepository.findById(form.getPersonaId())
                    .orElseThrow(() -> new BusinessRuleException("La persona ya no existe"));
            if (byDocument != null && !byDocument.getId().equals(persona.getId())) {
                throw new BusinessRuleException("El documento ya pertenece a otra persona");
            }
        } else {
            persona = byDocument == null ? new Persona() : byDocument;
        }

        String tipoPersona = form.getTipoPersona() == null ? "" : form.getTipoPersona().trim().toUpperCase(Locale.ROOT);
        if (!"NATURAL".equals(tipoPersona) && !"JURIDICA".equals(tipoPersona)) {
            throw new BusinessRuleException("Seleccione persona natural o empresa");
        }
        boolean juridica = "JURIDICA".equals(tipoPersona);
        boolean documentoCompatible = juridica ? "RUC".equals(tipoDocumento)
                : "DNI".equals(tipoDocumento) || "CE".equals(tipoDocumento);
        if (!documentoCompatible) {
            throw new BusinessRuleException("Persona natural debe usar DNI o CE; empresa debe usar RUC");
        }
        if ("DNI".equals(tipoDocumento) && !numeroDocumento.matches("\\d{8}")) {
            throw new BusinessRuleException("El DNI debe tener 8 dígitos");
        }
        if ("RUC".equals(tipoDocumento) && !numeroDocumento.matches("\\d{11}")) {
            throw new BusinessRuleException("El RUC debe tener 11 dígitos");
        }
        String nombreMostrado = juridica ? clean(form.getRazonSocial()) : clean(form.getNombreCompleto());
        if (nombreMostrado == null) {
            throw new BusinessRuleException(juridica
                    ? "La razón social es obligatoria"
                    : "El nombre completo es obligatorio");
        }

        persona.setTipoDocumento(tipoDocumento);
        persona.setNumeroDocumento(numeroDocumento);
        persona.setNombreMostrado(nombreMostrado);
        persona.setRazonSocial(juridica ? nombreMostrado : null);
        persona.setNombreComercial(clean(form.getNombreComercial()));
        persona.setDireccion(clean(form.getDireccion()));
        persona.setDistrito(clean(form.getDistrito()));
        persona.setProvincia(clean(form.getProvincia()));
        persona.setDepartamento(clean(form.getDepartamento()));
        persona.setTelefono(clean(form.getTelefono()));
        persona.setEmail(clean(form.getEmail()));
        persona.setActivo(Boolean.TRUE);
        return personaRepository.save(persona);
    }

    public void copyToForm(Persona persona, PersonaForm form) {
        form.setPersonaId(persona.getId());
        form.setTipoPersona(persona.getRazonSocial() == null ? "NATURAL" : "JURIDICA");
        form.setTipoDocumento(persona.getTipoDocumento());
        form.setNumeroDocumento(persona.getNumeroDocumento());
        form.setNombreCompleto(persona.getRazonSocial() == null ? persona.getNombreMostrado() : null);
        form.setRazonSocial(persona.getRazonSocial());
        form.setNombreComercial(persona.getNombreComercial());
        form.setDireccion(persona.getDireccion());
        form.setDistrito(persona.getDistrito());
        form.setProvincia(persona.getProvincia());
        form.setDepartamento(persona.getDepartamento());
        form.setTelefono(persona.getTelefono());
        form.setEmail(persona.getEmail());
    }

    private String normalize(String value) {
        String cleaned = clean(value);
        return cleaned == null ? null : cleaned.toUpperCase(Locale.ROOT);
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
