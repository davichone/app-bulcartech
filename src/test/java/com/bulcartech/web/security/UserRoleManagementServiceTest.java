package com.bulcartech.web.security;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.services.UserRoleManagementService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.session.SessionRegistryImpl;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRoleManagementServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final RoleRepository roles = mock(RoleRepository.class);
    private final SessionRegistryImpl sessions = new SessionRegistryImpl();
    private final UserRoleManagementService service = new UserRoleManagementService(users, roles, new AccessPolicy(), sessions);

    @Test void ordinaryUsersCannotAssignRolesEvenWhenCallingTheServiceDirectly() {
        assertThrows(AccessDeniedException.class, () -> service.assign(1L, 2L, AccessPolicyTest.actor("SECRETARIA")));
        verifyNoInteractions(users, roles);
    }

    @Test void administratorCannotGrantOrChangeDeveloperAccess() {
        prepare("USER", "DEVELOPER", "target");
        assertThrows(AccessDeniedException.class, () -> service.assign(1L, 2L, AccessPolicyTest.actor("ADMIN")));
        verify(users, never()).saveAndFlush(any());
    }

    @Test void administratorCannotRemoveTheirOwnAdministrativeAccess() {
        prepare("ADMIN", "SECRETARIA", "actor");
        assertThrows(InventoryBusinessException.class, () -> service.assign(1L, 2L, AccessPolicyTest.actor("ADMIN")));
        verify(users, never()).saveAndFlush(any());
    }

    @Test void developerCannotRemoveTheirOwnDeveloperAccess() {
        prepare("DEVELOPER", "ADMIN", "actor");
        assertThrows(InventoryBusinessException.class, () -> service.assign(1L, 2L, AccessPolicyTest.actor("DEVELOPER")));
        verify(users, never()).saveAndFlush(any());
    }

    @Test void assigningARoleExpiresOnlyTheAffectedUsersSessions() {
        User target = prepare("USER", "PERSONAL_PLANTA", "target");
        var principal = new AuthenticatedUser(1L, "target", "hidden", "USER", true);
        var other = new AuthenticatedUser(3L, "other", "hidden", "ADMIN", true);
        sessions.registerNewSession("target-session", principal);
        sessions.registerNewSession("other-session", other);
        service.assign(1L, 2L, AccessPolicyTest.actor("ADMIN"));
        assertEquals("PERSONAL_PLANTA", target.getRole().getNombre());
        assertNotNull(target.getUpdatedAt());
        assertTrue(sessions.getSessionInformation("target-session").isExpired());
        assertFalse(sessions.getSessionInformation("other-session").isExpired());
        verify(users).saveAndFlush(target);
    }

    private User prepare(String current, String next, String username) {
        var oldRole = new Role(); oldRole.setId(5L); oldRole.setNombre(current);
        var nextRole = new Role(); nextRole.setId(2L); nextRole.setNombre(next);
        var user = new User(); user.setId(1L); user.setUsername(username); user.setRole(oldRole);
        when(users.findByIdForUpdate(1L)).thenReturn(Optional.of(user));
        when(roles.findById(2L)).thenReturn(Optional.of(nextRole));
        return user;
    }
}
