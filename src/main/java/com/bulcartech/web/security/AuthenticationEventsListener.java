package com.bulcartech.web.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Listener de eventos de autenticación de Spring Security.
 * Registra accesos exitosos y fallidos para el servicio de prevención de fuerza bruta.
 */
@Component
public class AuthenticationEventsListener {

    private final LoginAttemptService loginAttemptService;
    private final HttpServletRequest request;

    public AuthenticationEventsListener(LoginAttemptService loginAttemptService, HttpServletRequest request) {
        this.loginAttemptService = loginAttemptService;
        this.request = request;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String clientIP = extractClientIP();
        loginAttemptService.loginSucceeded(clientIP);
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String clientIP = extractClientIP();
        loginAttemptService.loginFailed(clientIP);
    }

    private String extractClientIP() {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isBlank()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}

