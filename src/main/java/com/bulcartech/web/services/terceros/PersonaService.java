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

    public Persona resolveAndUpdate(PersonaForm form, Long expectedPersonaId) {
        return resolveAndUpdate(form, expectedPersonaId, true);
    }

    Persona resolveAndUpdate(PersonaForm form, Long expectedPersonaId, boolean updateNombreComercial) {
        if (expectedPersonaId != null && form.getPersonaId() != null && !expectedPersonaId.equals(form.getPersonaId()))
            throw new BusinessRuleException("La persona del formulario no corresponde al registro que está editando");
        String tipoDocumento = normalize(form.getTipoDocumento());
        String numeroDocumento = normalize(form.getNumeroDocumento());

        Persona byDocument = personaRepository
                .findByTipoDocumentoIgnoreCaseAndNumeroDocumentoIgnoreCase(tipoDocumento, numeroDocumento)
                .orElse(null);

        Persona persona;
        if (expectedPersonaId != null) {
            persona = personaRepository.findById(expectedPersonaId)
                    .orElseThrow(() -> new BusinessRuleException("La persona ya no existe"));
            if (byDocument != null && !byDocument.getId().equals(persona.getId())) {
                throw new BusinessRuleException("El documento ya pertenece a otra persona");
            }
        } else {
            if (byDocument != null) {
                if (!form.isUsarDatosPersonaExistente())
                    throw new BusinessRuleException("El documento ya existe. Para vincularlo sin cambiar sus datos, marque la opción de usar los datos registrados; para modificarlos, edite el registro existente.");
                return byDocument;
            }
            if (form.getPersonaId() != null)
                throw new BusinessRuleException("No se puede modificar una persona desde un registro nuevo");
            persona = new Persona();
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
        if ("CE".equals(tipoDocumento) && !numeroDocumento.matches("[0-9]{9}")) {
            throw new BusinessRuleException("El carné de extranjería debe tener 9 dígitos");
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
        if (updateNombreComercial) {
            persona.setNombreComercial(clean(form.getNombreComercial()));
        }
        persona.setDireccion(clean(form.getDireccion()));
        persona.setDistrito(clean(form.getDistrito()));
        persona.setProvincia(clean(form.getProvincia()));
        persona.setDepartamento(clean(form.getDepartamento()));
        persona.setTelefono(clean(form.getTelefono()));
        String email = clean(form.getEmail());
        persona.setEmail(email == null ? null : email.toLowerCase(Locale.ROOT));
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
