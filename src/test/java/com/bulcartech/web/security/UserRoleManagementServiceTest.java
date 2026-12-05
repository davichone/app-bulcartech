package com.bulcartech.web.security;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.entities.terceros.Empleado;
import com.bulcartech.web.services.terceros.StaffIdentityService;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.services.UserRoleManagementService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.mockito.ArgumentCaptor;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRoleManagementServiceTest {
    private final UserRepository users=mock(UserRepository.class);
    private final RoleRepository roles=mock(RoleRepository.class);
    private final SessionRegistryImpl sessions=new SessionRegistryImpl();
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    private final StaffIdentityService staff=mock(StaffIdentityService.class);
    private final UserRoleManagementService service=new UserRoleManagementService(users,roles,new AccessPolicy(),sessions,encoder,new PasswordPolicy(),staff);
    private final String secret="T7!qN8#vR2@x";

    @Test void nonAdministratorsCannotManageAnyAccountOrRolePermissions() {
        for(String role:List.of("SECRETARIA","GERENTE","ALMACENERO","PRODUCCION","ASISTENTE_CANTERA","DEVELOPER","USER")) {
            var actor=AccessPolicyTest.actor(role);
            assertThrows(AccessDeniedException.class,()->service.assign(1L,2L,actor));
            assertThrows(AccessDeniedException.class,()->service.create("cuenta",2L,secret,secret,"00000001","Ana Prueba","FEMENINO","ana@example.com",actor));
            assertThrows(AccessDeniedException.class,()->service.setActive(1L,false,actor));
            assertThrows(AccessDeniedException.class,()->service.resetPassword(1L,secret,secret,actor));
        }
        verifyNoInteractions(users,roles);
    }

    @Test void administratorCannotAssignARetiredRole() {
        prepare("SECRETARIA","DEVELOPER","target");
        assertThrows(InventoryBusinessException.class,()->service.assign(1L,2L,AccessPolicyTest.actor("ADMIN")));
        verify(users,never()).saveAndFlush(any());
    }

    @Test void legacyAliasesAreExcludedFromTheStaffRoleCatalogAndCannotBeAssigned() {
        var target = prepare("SECRETARIA", "VENDEDOR", "target");
        var legacy = roles.findById(2L).orElseThrow();
        when(roles.findAllByOrderByNombreAsc()).thenReturn(List.of(target.getRole(), legacy));
        var actor = AccessPolicyTest.actor("ADMIN");

        assertEquals(List.of("SECRETARIA"), service.roles(actor).stream()
                .map(UserRoleManagementService.RoleOption::name).toList());
        assertThrows(InventoryBusinessException.class, () -> service.assign(1L, 2L, actor));
        assertThrows(InventoryBusinessException.class,
                () -> service.create("nueva", 2L, secret, secret, "00000001", "Ana Prueba", "FEMENINO", "ana@example.com", actor));
        verify(users, never()).saveAndFlush(any());
    }

    @Test void administratorCannotRemoveTheirOwnAccessOrDeactivateThemselves() {
        prepare("ADMIN","SECRETARIA","actor");
        assertThrows(InventoryBusinessException.class,()->service.assign(1L,2L,AccessPolicyTest.actor("ADMIN")));
        assertThrows(InventoryBusinessException.class,()->service.setActive(1L,false,AccessPolicyTest.actor("ADMIN")));
        verify(users,never()).saveAndFlush(any());
    }

    @Test void creatingAccountHashesPasswordAndAssignsOnlyAnExistingBusinessRole() {
        prepare("SECRETARIA","PRODUCCION","target");
        var employee=new Empleado();
        when(staff.resolve("00000001","Ana Prueba","MASCULINO","ana@example.com")).thenReturn(employee);
        service.create("Operador.012345678901234",2L,secret,secret,"00000001","Ana Prueba","MASCULINO","ana@example.com",AccessPolicyTest.actor("ADMIN"));
        var saved=ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(saved.capture());
        assertSame(employee,saved.getValue().getEmpleado());
        assertEquals("operador.012345678901234",saved.getValue().getUsername());
        assertEquals("PRODUCCION",saved.getValue().getRole().getNombre());
        assertTrue(saved.getValue().getActivo());
        assertNotEquals(secret,saved.getValue().getPasswordHash());
        assertTrue(encoder.matches(secret,saved.getValue().getPasswordHash()));
    }

    @Test void rejectsNewAccountNamesLongerThanTwentyFourCharacters() {
        assertThrows(InventoryBusinessException.class,
                () -> service.create("a".repeat(25), 2L, secret, secret, "00000001", "Ana Prueba", "FEMENINO", "ana@example.com", AccessPolicyTest.actor("ADMIN")));
        verifyNoInteractions(users, roles, staff);
    }

    @Test void duplicatesWeakPasswordsAndConfirmationMismatchAreRejected() {
        prepare("SECRETARIA","SECRETARIA","target");
        when(users.existsByUsernameIgnoreCase("existente")).thenReturn(true);
        assertThrows(InventoryBusinessException.class,()->service.create("Existente",2L,secret,secret,"00000001","Ana Prueba","FEMENINO","ana@example.com",AccessPolicyTest.actor("ADMIN")));
        assertThrows(InventoryBusinessException.class,()->service.create("nueva",2L,"123","123","00000001","Ana Prueba","FEMENINO","ana@example.com",AccessPolicyTest.actor("ADMIN")));
        assertThrows(InventoryBusinessException.class,()->service.create("nueva",2L,secret,"diferente","00000001","Ana Prueba","FEMENINO","ana@example.com",AccessPolicyTest.actor("ADMIN")));
        verify(users,never()).saveAndFlush(any());
    }

    @Test void assigningRoleExpiresOnlyAffectedSessions() {
        var target=prepare("SECRETARIA","PRODUCCION","target");
        registerSessions();
        service.assign(1L,2L,AccessPolicyTest.actor("ADMIN"));
        assertEquals("PRODUCCION",target.getRole().getNombre());
        assertTrue(sessions.getSessionInformation("target").isExpired());
        assertFalse(sessions.getSessionInformation("other").isExpired());
    }

    @Test void deactivatingAnAccountAndResettingPasswordExpireSessions() {
        var target=prepare("SECRETARIA","SECRETARIA","target");
        target.setActivo(true); registerSessions();
        service.setActive(1L,false,AccessPolicyTest.actor("ADMIN"));
        assertFalse(target.getActivo());
        assertTrue(sessions.getSessionInformation("target").isExpired());
        service.resetPassword(1L,secret,secret,AccessPolicyTest.actor("ADMIN"));
        assertTrue(encoder.matches(secret,target.getPasswordHash()));
    }

    @Test void anAdministratorRevokedWhileWaitingForTheLockCannotDisableAnotherAdministrator() {
        var target=prepare("ADMIN","ADMIN","other");
        var actorAccount=new User(); actorAccount.setId(7L); actorAccount.setUsername("actor"); actorAccount.setActivo(false);
        actorAccount.setRole(target.getRole());
        when(users.findByIdForUpdate(7L)).thenReturn(Optional.of(actorAccount));
        var actor=new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L,"actor","hidden","ADMIN",true),"",AccessPolicyTest.actor("ADMIN").getAuthorities());

        assertThrows(AccessDeniedException.class,()->service.setActive(1L,false,actor));

        verify(users,never()).saveAndFlush(any());
    }

    private void registerSessions() {
        sessions.registerNewSession("target",new AuthenticatedUser(1L,"target","hidden","SECRETARIA",true));
        sessions.registerNewSession("other",new AuthenticatedUser(3L,"other","hidden","ADMIN",true));
    }

    private User prepare(String current,String next,String username) {
        var admin=new Role(); admin.setId(9L); admin.setNombre("ADMIN");
        when(roles.lockAdministrator()).thenReturn(Optional.of(admin));
        var oldRole=new Role(); oldRole.setId(5L); oldRole.setNombre(current);
        var nextRole=new Role(); nextRole.setId(2L); nextRole.setNombre(next);
        var user=new User(); user.setId(1L); user.setUsername(username); user.setRole(oldRole);
        when(users.findByIdForUpdate(1L)).thenReturn(Optional.of(user));
        when(roles.findById(2L)).thenReturn(Optional.of(nextRole));
        return user;
    }
}
