package com.bulcartech.web.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class LoginDestinationResolver {

    public String resolve(Authentication authentication) {
        String role = authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser principal
                ? principal.getRole()
                : "USER";
        return switch (role) {
            case "ADMIN", "ADMINISTRADOR" -> "/dashboard";
            case "PRODUCCION" -> "/produccion/registros";
            case "EXTRACCION" -> "/extraccion/registros";
            default -> "/dashboard";
        };
    }
}
