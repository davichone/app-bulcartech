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
    private final ClientAddressResolver addresses;

    public AuthenticationEventsListener(LoginAttemptService loginAttemptService, HttpServletRequest request, ClientAddressResolver addresses) {
        this.loginAttemptService = loginAttemptService;
        this.request = request;
        this.addresses = addresses;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String clientIP = addresses.resolve(request);
        loginAttemptService.loginSucceeded(clientIP);
    }

    @EventListener
    public void onFailure(AuthenticationFailureBadCredentialsEvent event) {
        String clientIP = addresses.resolve(request);
        loginAttemptService.loginFailed(clientIP);
    }

}

