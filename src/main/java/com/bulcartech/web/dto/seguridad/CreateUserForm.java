package com.bulcartech.web.dto.seguridad;

import com.bulcartech.web.security.PasswordPolicy;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserForm {
    @NotBlank(message = "Ingrese el DNI del empleado")
    @Pattern(regexp = "[0-9]{8}", message = "El DNI debe tener 8 dígitos")
    private String dni;
    @Size(max = 150, message = "Use hasta 150 caracteres")
    private String staffName;
    @NotBlank(message = "Seleccione el sexo")
    @Pattern(regexp = "MASCULINO|FEMENINO", message = "Seleccione Masculino o Femenino")
    private String sexo;
    @NotBlank(message = "Ingrese el correo electrónico")
    @Email(message = "Ingrese un correo electrónico válido")
    @Pattern(regexp = "(?i)[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@gmail\\.com",
            message = "Ingrese un correo Gmail que termine en @gmail.com")
    @Size(max = 150, message = "Use hasta 150 caracteres")
    private String email;

    @NotBlank(message = "Ingrese un usuario")
    @Pattern(regexp = "[a-zA-Z0-9._-]{3,24}", message = "El usuario debe tener de 3 a 24 letras, números, puntos, guiones o guiones bajos")
    private String username;
    @NotNull(message = "Seleccione un rol")
    @Positive(message = "Seleccione un rol válido")
    private Long roleId;
    @NotBlank(message = "Ingrese una contraseña")
    @Size(max = PasswordPolicy.MAX_LENGTH, message = PasswordPolicy.MAX_LENGTH_MESSAGE)
    private String password;
    @NotBlank(message = "Confirme la contraseña")
    @Size(max = PasswordPolicy.MAX_LENGTH, message = PasswordPolicy.MAX_LENGTH_MESSAGE)
    private String confirmation;
}
