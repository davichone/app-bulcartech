package com.bulcartech.web.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {
    private static final Logger log = LoggerFactory.getLogger(LoginFailureHandler.class);
    private final LoginAttemptService attempts;
    private final ClientAddressResolver addresses;

    public LoginFailureHandler(LoginAttemptService attempts, ClientAddressResolver addresses) {
        this.attempts = attempts;
        this.addresses = addresses;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                       AuthenticationException exception) throws IOException, ServletException {
        String outcome = "failed";
        String address = addresses.resolve(request);
        try {
            attempts.loginFailed(address);
            if (attempts.isBlocked(address)) outcome = "blocked";
        } catch (RuntimeException failure) {
            log.error("No se pudo registrar el intento fallido de inicio de sesión", failure);
        }
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login?loginOutcome=" + outcome));
    }
}
