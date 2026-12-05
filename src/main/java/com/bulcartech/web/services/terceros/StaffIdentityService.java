package com.bulcartech.web.services.terceros;

import com.bulcartech.web.entities.terceros.Empleado;
import com.bulcartech.web.entities.terceros.Persona;
import com.bulcartech.web.repositories.EmpleadoRepository;
import com.bulcartech.web.repositories.PersonaRepository;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StaffIdentityService {
    private final PersonaRepository people;
    private final EmpleadoRepository employees;
    private final UserRepository users;
    private final ConsultaDocumentoService documents;

    public record Identity(String nombre, String sexo, String email, boolean existePersona, boolean existeEmpleado) {}

    public Identity lookup(String dni) {
        validateDni(dni);
        var person = people.findByTipoDocumentoIgnoreCaseAndNumeroDocumentoIgnoreCase("DNI", dni);
        if (person.isPresent()) {
            var existing = person.get();
            var employee = employees.findByPersonaId(existing.getId());
            employee.ifPresent(this::requireAvailable);
            return new Identity(existing.getNombreMostrado(), normalizeSexo(existing.getSexo()), existing.getEmail(), true, employee.isPresent());
        }
        var details = documents.consultar("DNI", dni);
        String name = details.nombre().replace(',', ' ').replaceAll("\\s+", " ").strip();
        return new Identity(name, normalizeSexo(details.sexo()), null, false, false);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Empleado resolve(String dni, String name, String sexo, String email) {
        validateDni(dni);
        Persona person = people.findOneByTipoDocumentoIgnoreCaseAndNumeroDocumento("DNI", dni)
                .orElseGet(() -> createPerson(dni, name));
        person.setSexo(normalizeSexo(sexo));
        person.setEmail(email == null ? null : email.strip().toLowerCase(Locale.ROOT));
        people.save(person);
        var existing = employees.findByPersonaId(person.getId());
        if (existing.isPresent()) {
            var employee = existing.get();
            requireAvailable(employee);
            return employee;
        }
        var employee = new Empleado();
        employee.setPersona(person);
        employee.setActivo(true);
        employee.setCreatedAt(LocalDateTime.now());
        return employees.save(employee);
    }

    private Persona createPerson(String dni, String name) {
        String cleanName = name == null ? "" : name.strip();
        if (cleanName.isEmpty() || cleanName.length() > 150 || !cleanName.matches("[\\p{L}\\p{M} .'’\\-]+")) {
            throw new InventoryBusinessException("Ingrese el nombre completo del empleado, con hasta 150 caracteres.");
        }
        var person = new Persona();
        person.setTipoDocumento("DNI");
        person.setNumeroDocumento(dni);
        person.setNombreMostrado(cleanName);
        return people.save(person);
    }

    private void requireAvailable(Empleado employee) {
        if (!Boolean.TRUE.equals(employee.getActivo())) {
            throw new InventoryBusinessException("La ficha del empleado está inactiva.");
        }
        if (users.existsByEmpleadoId(employee.getId())) {
            throw new InventoryBusinessException("El empleado ya tiene una cuenta vinculada.");
        }
    }

    private void validateDni(String dni) {
        if (dni == null || !dni.matches("[0-9]{8}")) {
            throw new InventoryBusinessException("Ingrese un DNI de 8 dígitos.");
        }
    }

    private String normalizeSexo(String value) {
        if (value == null) return null;
        return switch (value.strip().toUpperCase(Locale.ROOT)) {
            case "M", "MALE", "MASCULINO", "HOMBRE" -> "MASCULINO";
            case "F", "FEMALE", "FEMENINO", "MUJER" -> "FEMENINO";
            default -> null;
        };
    }
}
