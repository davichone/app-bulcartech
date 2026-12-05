package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@com.bulcartech.web.validation.ValidForm
public class PersonaForm {
    private boolean usarDatosPersonaExistente;
    @Positive(message = "Seleccione un registro válido")
    private Long personaId;

    @NotBlank(message = "Seleccione el tipo de persona")
    @Pattern(regexp = "NATURAL|JURIDICA", message = "Seleccione persona natural o empresa")
    private String tipoPersona = "NATURAL";

    @NotBlank(message = "Seleccione el tipo de documento")
    @Size(max = 10)
    @Pattern(regexp = "DNI|RUC|CE", message = "Seleccione DNI, RUC o CE")
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 15)
    @Pattern(regexp = "[A-Za-z0-9-]+", message = "El documento contiene caracteres no válidos")
    private String numeroDocumento;

    @Size(max = 150)
    @Pattern(regexp = "[\\p{L}\\p{M} .’'\\-]*", message = "El nombre solo admite letras, espacios, apóstrofes, puntos y guiones")
    private String nombreCompleto;

    @Size(max = 200)
    private String razonSocial;

    @Size(max = 150)
    private String nombreComercial;

    @Size(max = 250)
    private String direccion;

    @Size(max = 100)
    private String distrito;

    @Size(max = 100)
    private String provincia;

    @Size(max = 100)
    private String departamento;

    @Size(max = 20)
    @Pattern(regexp = "(?:|(?=.*\\d)[0-9+() -]{7,20})", message = "El teléfono solo admite números y los símbolos +, paréntesis, espacios o guiones")
    private String telefono;

    @Email(message = "Ingrese un correo válido")
    @Pattern(regexp = "(?:|(?i)(?=[^@]{1,64}@)[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@gmail\\.com)",
            message = "Ingrese un correo Gmail, por ejemplo usuario@gmail.com")
    @Size(max = 150)
    private String email;

}
