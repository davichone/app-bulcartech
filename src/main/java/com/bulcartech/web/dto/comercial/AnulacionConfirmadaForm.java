package com.bulcartech.web.dto.comercial;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AnulacionConfirmadaForm {
    private LocalDate fecha = LocalDate.now();
    private String motivo;
    private Long cuentaFinancieraId;
}
