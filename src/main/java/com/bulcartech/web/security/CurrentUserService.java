package com.bulcartech.web.security;

import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.repositories.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<Long> getCurrentUserId() {
        Authentication authentication = currentAuthentication();
        if (authentication == null) {
            return Optional.empty();
        }

        if (authentication.getPrincipal() instanceof AuthenticatedUser principal) {
            return Optional.of(principal.getId());
        }

        return userRepository.findByUsername(authentication.getName()).map(User::getId);
    }

    public User requireCurrentUser() {
        Long id = getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("No existe un usuario autenticado"));
        return userRepository.getReferenceById(id);
    }

    public Optional<User> getCurrentUser() {
        return getCurrentUserId().map(userRepository::getReferenceById);
    }

    public Optional<AuthenticatedUser> getPrincipal() {
        Authentication authentication = currentAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser principal) {
            return Optional.of(principal);
        }
        return Optional.empty();
    }

    private Authentication currentAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return authentication;
    }
}
