package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteForm extends PersonaForm {

    private Long clienteId;
    @Size(max = 20)
    private String codigoCliente;
}
