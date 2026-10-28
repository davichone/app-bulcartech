package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class PersonaForm {
    private Long personaId;

    @NotBlank(message = "Seleccione el tipo de persona")
    private String tipoPersona = "NATURAL";

    @NotBlank(message = "Seleccione el tipo de documento")
    @Size(max = 10)
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 15)
    @Pattern(regexp = "[A-Za-z0-9-]+", message = "El documento contiene caracteres no válidos")
    private String numeroDocumento;

    @Size(max = 150)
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
    @Size(max = 150)
    private String email;

}
