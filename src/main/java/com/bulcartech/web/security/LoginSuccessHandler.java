package com.bulcartech.web.security;

import com.bulcartech.web.repositories.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final AccessPolicy accessPolicy;

    public LoginSuccessHandler(UserRepository userRepository, AccessPolicy accessPolicy) {
        this.userRepository = userRepository;
        this.accessPolicy = accessPolicy;
        setDefaultTargetUrl("/dashboard");
        setAlwaysUseDefaultTargetUrl(true);
    }

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (authentication.getPrincipal() instanceof AuthenticatedUser principal) {
            userRepository.updateLastAccess(principal.getId(), LocalDateTime.now());
        }
        new HttpSessionRequestCache().removeRequest(request, response);
        clearAuthenticationAttributes(request);
        String target = accessPolicy.home(authentication);
        String separator = target.contains("?") ? "&" : "?";
        getRedirectStrategy().sendRedirect(request, response, target + separator + "loginSuccess=true");
    }
}
