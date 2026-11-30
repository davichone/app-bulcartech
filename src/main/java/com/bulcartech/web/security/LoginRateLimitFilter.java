package com.bulcartech.web.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;






@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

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
            if (loginAttemptService.isBlocked(clientIP)) {
                response.sendRedirect(request.getContextPath() + "/login?blocked=true");
                return;
            }
            if (username == null || username.isBlank() || username.length() > 50
                    || !new PasswordPolicy().acceptsLogin(password, username)) {
                loginAttemptService.loginFailed(clientIP);
                String outcome = loginAttemptService.isBlocked(clientIP) ? "blocked=true" : "error=true";
                response.sendRedirect(request.getContextPath() + "/login?" + outcome);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

}

