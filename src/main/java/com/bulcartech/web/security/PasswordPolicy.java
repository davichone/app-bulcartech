package com.bulcartech.web.security;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.Locale;


@Component
public class PasswordPolicy {
    public static final int MAX_LENGTH = 12;
    public static final String MAX_LENGTH_MESSAGE = "Use como máximo 12 caracteres";
    public static final String DESCRIPTION = "Hasta 12 caracteres, con mayúscula, minúscula, número y símbolo. Evite claves comunes y el nombre de usuario.";

    public boolean accepts(String password, String username) {
        return password != null && password.length() <= MAX_LENGTH && acceptsLogin(password, username);
    }

    public boolean acceptsLogin(String password, String username) {
        if (password == null) return false;
        int length = password.codePointCount(0, password.length());
        if (length > 64 || password.getBytes(StandardCharsets.UTF_8).length > 72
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
