package com.bulcartech.web.security;

import com.bulcartech.web.config.RoleCatalogInitializer;
import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.repositories.RoleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoleCatalogInitializerTest {
    private final RoleRepository roles = mock(RoleRepository.class);
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);

    private Role role(long id, String name) {
        var role = new Role();
        role.setId(id);
        role.setNombre(name);
        return role;
    }

    private void existingCatalog() {
        for (var definition : BusinessRole.values()) {
            when(roles.findFirstByNombreIgnoreCase(definition.name()))
                    .thenReturn(Optional.of(role(100 + definition.ordinal(), definition.name())));
        }
    }

    @Test void reassignsUsersBeforeDeletingHeadRolesWithoutGrantingAdministratorAccess() {
        existingCatalog();
        var sales = role(1, "JEFE_VENTAS");
        var warehouse = role(2, "Jefe de Almacén");
        var admin = role(3, "ADMIN");
        when(roles.findAllByOrderByNombreAsc()).thenReturn(List.of(sales, warehouse, admin));

        new RoleCatalogInitializer(roles, jdbc).run(null);

        var order = inOrder(jdbc, roles);
        String sql = "update seguridad.usuarios set role_id=?, updated_at=current_timestamp where role_id=?";
        order.verify(jdbc).update(sql, (long) (100 + BusinessRole.SECRETARIA.ordinal()), 1L);
        order.verify(roles).delete(sales);
        order.verify(jdbc).update(sql, (long) (100 + BusinessRole.ALMACENERO.ordinal()), 2L);
        order.verify(roles).delete(warehouse);
        verify(roles, never()).delete(admin);
        verifyNoMoreInteractions(jdbc);
        assertTrue(BusinessRole.resolve("JEFE_VENTAS").isEmpty());
        assertTrue(BusinessRole.resolve("JEFE_ALMACEN").isEmpty());
        assertEquals(BusinessRole.ADMIN, BusinessRole.resolve("Administrador").orElseThrow());
        assertEquals(BusinessRole.GERENTE, BusinessRole.resolve("Gerente").orElseThrow());
    }

    @Test void subsequentStartupDoesNotChangeUsersWhenNoHeadRolesRemain() {
        existingCatalog();
        when(roles.findAllByOrderByNombreAsc()).thenReturn(List.of(role(1, "ADMIN"), role(2, "GERENTE")));

        new RoleCatalogInitializer(roles, jdbc).run(null);

        verifyNoInteractions(jdbc);
        verify(roles, never()).delete(any(Role.class));
    }

    @Test void migratesLegacyDeveloperAndAdministrationAndDisablesGenericAccounts() {
        existingCatalog();
        var developer=role(1,"DEVELOPER");
        var administration=role(2,"ADMINISTRACION");
        var generic=role(3,"USER");
        when(roles.findAllByOrderByNombreAsc()).thenReturn(List.of(developer,administration,generic));

        new RoleCatalogInitializer(roles,jdbc).run(null);

        String sql="update seguridad.usuarios set role_id=?, updated_at=current_timestamp where role_id=?";
        verify(jdbc).update(sql,(long)(100+BusinessRole.ADMIN.ordinal()),1L);
        verify(jdbc).update(sql,(long)(100+BusinessRole.GERENTE.ordinal()),2L);
        verify(jdbc).update("update seguridad.usuarios set role_id=null, activo=false, updated_at=current_timestamp where role_id=?",3L);
        verify(roles).delete(developer);
        verify(roles).delete(administration);
        verify(roles).delete(generic);
        assertEquals(7,BusinessRole.values().length);
    }
}
