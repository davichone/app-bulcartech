package com.bulcartech.web.security;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Organization policy; the byte limit prevents BCrypt truncation. */
@Component
public class PasswordPolicy {
    public static final String DESCRIPTION = "De 12 a 64 caracteres, con mayúscula, minúscula, número y símbolo. Máximo 72 bytes UTF-8; sin claves comunes ni el nombre de usuario.";

    public boolean accepts(String password, String username) {
        if (password == null) return false;
        int length = password.codePointCount(0, password.length());
        if (length < 12 || length > 64 || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.codePoints().anyMatch(Character::isISOControl)) return false;
        if (!password.codePoints().anyMatch(Character::isUpperCase)
                || !password.codePoints().anyMatch(Character::isLowerCase)
                || !password.codePoints().anyMatch(Character::isDigit)
                || !password.codePoints().anyMatch(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c))) return false;
        String lower = password.toLowerCase(Locale.ROOT);
        if (username != null && username.length() >= 3 && lower.contains(username.toLowerCase(Locale.ROOT))) return false;
        return java.util.stream.Stream.of("password", "contraseña", "contrasena", "qwerty", "123456", "abcdef")
                .noneMatch(lower::contains);
    }

    public void validate(String password, String username) {
        if (!accepts(password, username))
            throw new com.bulcartech.web.services.inventario.InventoryBusinessException(DESCRIPTION);
    }
}
