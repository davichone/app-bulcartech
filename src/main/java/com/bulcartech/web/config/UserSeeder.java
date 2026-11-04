package com.bulcartech.web.config;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class UserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // Edita aquí los usuarios que quieras crear.
    private final List<SeedUser> users = List.of(
            new SeedUser("luis", "c123", "produccion"),
            new SeedUser("cris", "123", "admin")
    );

    @Override
    public void run(String... args) {
        for (SeedUser seed : users) {
            Role role = roleRepository.findByNombreIgnoreCase(seed.role())
                    .orElseThrow(() -> new IllegalStateException("No existe el rol: " + seed.role()));

            LocalDateTime now = LocalDateTime.now();
            User user = userRepository.findByUsername(seed.username()).orElseGet(User::new);
            if (user.getId() == null) {
                user.setCreatedAt(now);
            }
            user.setUsername(seed.username());
            user.setPasswordHash(passwordEncoder.encode(seed.password()));
            user.setRole(role);
            user.setActivo(true);
            user.setUpdatedAt(now);
            userRepository.save(user);
        }
    }

    private record SeedUser(String username, String password, String role) {}
}
