package com.bulcartech.web.services;

import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.security.AuthenticatedUser;
import com.bulcartech.web.security.BusinessRole;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@NullMarked
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        String role = user.getRole() == null
                ? ""
                : normalizeRole(user.getRole().getNombre());

        return new AuthenticatedUser(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                role,
                Boolean.TRUE.equals(user.getActivo()) && BusinessRole.resolve(role).isPresent()
        );
    }

    private String normalizeRole(String role) {
        return BusinessRole.normalize(role);
    }
}
