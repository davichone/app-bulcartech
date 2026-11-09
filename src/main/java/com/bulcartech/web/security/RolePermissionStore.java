package com.bulcartech.web.security;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

@Service
@DependsOnDatabaseInitialization
@DependsOn("entityManagerFactory")
public class RolePermissionStore {
    private final JdbcTemplate jdbc;
    public RolePermissionStore(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @PostConstruct public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("bd/role-permissions.sql")).execute(jdbc.getDataSource());
    }

    public Optional<Set<Permission>> find(BusinessRole role) {
        var request = RequestContextHolder.getRequestAttributes();
        String key = RolePermissionStore.class.getName() + "." + role.name();
        if (request != null && request.getAttribute(key, RequestAttributes.SCOPE_REQUEST) instanceof Set<?> cached) {
            var result = EnumSet.noneOf(Permission.class);
            for (var permission : cached) result.add((Permission) permission);
            return Optional.of(Set.copyOf(result));
        }
        var rows = jdbc.query("""
                select p.permission from seguridad.role_access_settings s
                join seguridad.roles r on r.id=s.role_id
                left join seguridad.role_permissions p on p.role_id=s.role_id
                where upper(r.nombre)=?
                """, (rs, index) -> rs.getString(1), role.name());
        if (rows.isEmpty()) return Optional.empty();
        var result = EnumSet.noneOf(Permission.class);
        for (var value : rows) if (value != null) {
            try { result.add(Permission.valueOf(value)); }
            catch (IllegalArgumentException ignored) { }
        }
        var permissions = Set.copyOf(result);
        if (request != null) request.setAttribute(key, permissions, RequestAttributes.SCOPE_REQUEST);
        return Optional.of(permissions);
    }

    @Transactional public void save(long roleId, Set<Permission> permissions) {
        jdbc.update("insert into seguridad.role_access_settings(role_id) values (?) on conflict (role_id) do update set updated_at=current_timestamp", roleId);
        jdbc.update("delete from seguridad.role_permissions where role_id=?", roleId);
        for (var permission : permissions)
            jdbc.update("insert into seguridad.role_permissions(role_id,permission) values (?,?)", roleId, permission.name());
    }
}
