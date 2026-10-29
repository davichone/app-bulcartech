package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteForm extends PersonaForm {

    @Positive(message = "Seleccione un registro válido")
    private Long clienteId;
    @Size(max = 20)
    @Pattern(regexp = "[A-Za-z0-9._/-]*", message = "El c?digo admite letras, n?meros, puntos, guiones y barras, sin espacios")
    private String codigoCliente;
}
