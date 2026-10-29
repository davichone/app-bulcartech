package com.bulcartech.web.dto.seguridad;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleAssignmentForm {
    @NotNull(message = "Seleccione un rol")
    @Positive(message = "Seleccione un rol válido")
    private Long roleId;
}
