package com.bulcartech.web.dto.seguridad;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserForm {
    @NotBlank(message = "Ingrese un nombre de cuenta")
    @Pattern(regexp = "[a-zA-Z0-9._-]{3,50}", message = "La cuenta debe tener de 3 a 50 letras, números, puntos, guiones o guiones bajos")
    private String username;
    @NotNull(message = "Seleccione un rol")
    @Positive(message = "Seleccione un rol válido")
    private Long roleId;
    @NotBlank(message = "Ingrese una contraseña")
    private String password;
    @NotBlank(message = "Confirme la contraseña")
    private String confirmation;
}
