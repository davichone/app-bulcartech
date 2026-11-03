package com.bulcartech.web.security;

import com.bulcartech.web.config.DeviceInterceptor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class LoginDestinationResolver {

    public String resolve(Authentication authentication, String userAgent) {
        String role = authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser principal
                ? principal.getRole()
                : "USER";
        boolean mobileApp = userAgent != null && userAgent.contains(DeviceInterceptor.MOBILE_APP_USER_AGENT_MARKER);

        return switch (role) {
            case "ADMIN", "ADMINISTRADOR" -> mobileApp
                    ? "/produccion/registros/movil"
                    : "/dashboard";
            case "PRODUCCION" -> mobileApp
                    ? "/produccion/registros/movil"
                    : "/produccion/registros";
            case "EXTRACCION" -> "/extraccion/registros";
            default -> "/dashboard";
        };
    }
}
