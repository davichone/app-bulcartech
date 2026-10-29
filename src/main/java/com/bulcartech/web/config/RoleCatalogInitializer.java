package com.bulcartech.web.config;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.security.BusinessRole;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Adds the role catalog without assigning users or changing existing roles. */
@Component
public class RoleCatalogInitializer implements ApplicationRunner {
    private final RoleRepository roles;
    public RoleCatalogInitializer(RoleRepository roles) { this.roles = roles; }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (var definition : BusinessRole.values()) {
            if (roles.findFirstByNombreIgnoreCase(definition.name()).isPresent()) continue;
            var role = new Role(); role.setNombre(definition.name()); role.setDescripcion(definition.getLabel());
            roles.save(role);
        }
    }
}
