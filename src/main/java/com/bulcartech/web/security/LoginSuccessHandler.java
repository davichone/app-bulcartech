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

@Component
public class LoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private static final String LOGIN_DESTINATION_ATTRIBUTE = LoginSuccessHandler.class.getName() + ".destination";

    private final UserRepository userRepository;
    private final LoginDestinationResolver destinationResolver;

    public LoginSuccessHandler(UserRepository userRepository, LoginDestinationResolver destinationResolver) {
        this.userRepository = userRepository;
        this.destinationResolver = destinationResolver;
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
        request.setAttribute(LOGIN_DESTINATION_ATTRIBUTE,
                destinationResolver.resolve(authentication, request.getHeader("User-Agent")));
        super.onAuthenticationSuccess(request, response, authentication);
    }

    @Override
    protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response) {
        Object destination = request.getAttribute(LOGIN_DESTINATION_ATTRIBUTE);
        return destination instanceof String target ? target : super.determineTargetUrl(request, response);
    }
}
