package com.bulcartech.web.config;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.security.BusinessRole;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;


@Component
public class RoleCatalogInitializer implements ApplicationRunner {
    private final RoleRepository roles;
    private final JdbcTemplate jdbc;
    public RoleCatalogInitializer(RoleRepository roles, JdbcTemplate jdbc) {
        this.roles = roles;
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (var definition : BusinessRole.values()) {
            if (roles.findFirstByNombreIgnoreCase(definition.name()).isPresent()) continue;
            var role = new Role(); role.setNombre(definition.name()); role.setDescripcion(definition.getLabel());
            roles.saveAndFlush(role);
        }
        for (var role : roles.findAllByOrderByNombreAsc()) {
            BusinessRole replacement = switch (BusinessRole.normalize(role.getNombre())) {
                case "JEFE_VENTAS", "JEFE_DE_VENTAS" -> BusinessRole.SECRETARIA;
                case "DEVELOPER", "DESARROLLADOR" -> BusinessRole.ADMIN;
                case "ADMINISTRACION", "ADMINISTRATIVO", "ADMINISTRATIVA" -> BusinessRole.GERENTE;
                case "JEFE_ALMACEN", "JEFE_DE_ALMACEN" -> BusinessRole.ALMACENERO;
                default -> BusinessRole.resolve(role.getNombre())
                        .filter(definition -> definition == BusinessRole.PRODUCCION)
                        .filter(definition -> !definition.name().equalsIgnoreCase(role.getNombre()))
                        .orElse(null);
            };
            if (replacement == null) continue;
            var target = roles.findFirstByNombreIgnoreCase(replacement.name()).orElseThrow();
            jdbc.update("update seguridad.usuarios set role_id=?, updated_at=current_timestamp where role_id=?",
                    target.getId(), role.getId());
        }
        roles.flush();
    }
}
