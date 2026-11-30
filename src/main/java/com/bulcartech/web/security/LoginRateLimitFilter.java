package com.bulcartech.web.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;






@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(LoginRateLimitFilter.class);

    private final LoginAttemptService loginAttemptService;
    private final ClientAddressResolver addresses;

    public LoginRateLimitFilter(LoginAttemptService loginAttemptService) {
        this(loginAttemptService, new ClientAddressResolver(""));
    }

    @org.springframework.beans.factory.annotation.Autowired
    public LoginRateLimitFilter(LoginAttemptService loginAttemptService, ClientAddressResolver addresses) {
        this.loginAttemptService = loginAttemptService;
        this.addresses = addresses;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(request.getServletPath())) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String clientIP = addresses.resolve(request);
            try {
                if (loginAttemptService.isBlocked(clientIP)) {
                    response.sendRedirect(request.getContextPath() + "/login?loginOutcome=blocked");
                    return;
                }
            } catch (RuntimeException failure) {
                log.error("No se pudo consultar el bloqueo de inicio de sesión", failure);
            }
            if (username == null || username.isBlank() || username.length() > 50
                    || !new PasswordPolicy().acceptsLogin(password, username)) {
                String outcome = "failed";
                try {
                    loginAttemptService.loginFailed(clientIP);
                    if (loginAttemptService.isBlocked(clientIP)) outcome = "blocked";
                } catch (RuntimeException failure) {
                    log.error("No se pudo registrar el intento de inicio de sesión", failure);
                }
                response.sendRedirect(request.getContextPath() + "/login?loginOutcome=" + outcome);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

}

