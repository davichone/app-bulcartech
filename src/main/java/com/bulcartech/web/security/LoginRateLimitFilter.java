package com.bulcartech.web.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Filtro de seguridad que intercepta peticiones al endpoint de login.
 * Si la dirección IP cliente se encuentra bloqueada por exceso de intentos fallidos,
 * se deniega el intento inmediatamente antes de consultar la base de datos o ejecutar algoritmos de hash.
 */
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private final LoginAttemptService loginAttemptService;

    public LoginRateLimitFilter(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod()) && "/login".equals(request.getServletPath())) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            if (username == null || username.isBlank() || username.length() > 50
                    || password == null || password.isEmpty()
                    || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                response.sendRedirect(request.getContextPath() + "/login?error");
                return;
            }
            String clientIP = extractClientIP(request);
            if (loginAttemptService.isBlocked(clientIP)) {
                response.sendRedirect(request.getContextPath() + "/login?blocked=true");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isBlank()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}

