package com.bulcartech.web.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {
    private final LoginAttemptService attempts;
    private final ClientAddressResolver addresses;

    public LoginFailureHandler(LoginAttemptService attempts, ClientAddressResolver addresses) {
        this.attempts = attempts;
        this.addresses = addresses;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                       AuthenticationException exception) throws IOException, ServletException {
        String outcome = attempts.isBlocked(addresses.resolve(request)) ? "blocked=true" : "error=true";
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login?" + outcome));
    }
}
