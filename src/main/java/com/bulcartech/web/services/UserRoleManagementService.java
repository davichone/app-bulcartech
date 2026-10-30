package com.bulcartech.web.services;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.security.*;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class UserRoleManagementService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final AccessPolicy policy;
    private final SessionRegistry sessions;

    public UserRoleManagementService(UserRepository users, RoleRepository roles, AccessPolicy policy, SessionRegistry sessions) {
        this.users = users; this.roles = roles; this.policy = policy; this.sessions = sessions;
    }

    public record UserRow(Long id, String username, String roleName, Long roleId, boolean active, boolean editable) { }
    public record RoleOption(Long id, String name, String label) { }

    @Transactional(readOnly = true)
    public List<UserRow> users(Authentication actor) {
        requireAdministrator(actor);
        return users.findAllByOrderByUsernameAsc().stream().map(user -> {
            var role = user.getRole();
            boolean developer = role != null && BusinessRole.resolve(role.getNombre()).orElse(BusinessRole.USER) == BusinessRole.DEVELOPER;
            return new UserRow(user.getId(), user.getUsername(), role == null ? "Sin rol" : role.getNombre(),
                    role == null ? null : role.getId(), Boolean.TRUE.equals(user.getActivo()),
                    !developer || policy.hasRole(actor, BusinessRole.DEVELOPER));
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleOption> roles(Authentication actor) {
        requireAdministrator(actor);
        return roles.findAllByOrderByNombreAsc().stream()
                .filter(role -> BusinessRole.resolve(role.getNombre()).isPresent())
                .filter(role -> BusinessRole.resolve(role.getNombre()).orElseThrow() != BusinessRole.DEVELOPER
                        || policy.hasRole(actor, BusinessRole.DEVELOPER))
                .map(role -> new RoleOption(role.getId(), role.getNombre(), BusinessRole.resolve(role.getNombre()).orElseThrow().getLabel()))
                .toList();
    }

    @Transactional
    public void assign(Long userId, Long roleId, Authentication actor) {
        requireAdministrator(actor);
        if (userId == null || roleId == null || userId <= 0 || roleId <= 0)
            throw new InventoryBusinessException("Seleccione un usuario y un rol válidos");
        var user = users.findByIdForUpdate(userId)
                .orElseThrow(() -> new InventoryBusinessException("El usuario no existe"));
        Role role = roles.findById(roleId).orElseThrow(() -> new InventoryBusinessException("El rol no existe"));
        var next = BusinessRole.resolve(role.getNombre())
                .orElseThrow(() -> new InventoryBusinessException("El rol seleccionado no pertenece al catálogo operativo"));
        var previous = user.getRole() == null ? BusinessRole.USER
                : BusinessRole.resolve(user.getRole().getNombre()).orElse(BusinessRole.USER);
        if ((next == BusinessRole.DEVELOPER || previous == BusinessRole.DEVELOPER)
                && !policy.hasRole(actor, BusinessRole.DEVELOPER))
            throw new AccessDeniedException("Solo un desarrollador puede modificar este nivel de acceso");
        if (user.getUsername().equalsIgnoreCase(actor.getName()) && previous == BusinessRole.DEVELOPER && next != BusinessRole.DEVELOPER)
            throw new InventoryBusinessException("No puede quitarse su propio rol de desarrollador");
        if (user.getUsername().equalsIgnoreCase(actor.getName()) && next != BusinessRole.ADMIN && next != BusinessRole.DEVELOPER)
            throw new InventoryBusinessException("No puede quitarse su propio acceso a la administración de usuarios");
        if (user.getRole() != null && Objects.equals(user.getRole().getId(), roleId)) return;
        user.setRole(role); user.setUpdatedAt(LocalDateTime.now());
        users.saveAndFlush(user);
        // Revoke old sessions only after the database change has committed successfully.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { expireSessions(userId, user.getUsername()); }
            });
        } else expireSessions(userId, user.getUsername());
    }

    private void expireSessions(Long userId, String username) {
        for (Object principal : sessions.getAllPrincipals()) {
            boolean matches = principal instanceof AuthenticatedUser user && Objects.equals(userId, user.getId());
            if (!matches && principal instanceof org.springframework.security.core.userdetails.UserDetails details)
                matches = username.equals(details.getUsername());
            if (matches) sessions.getAllSessions(principal, false).forEach(session -> session.expireNow());
        }
    }

    private void requireAdministrator(Authentication actor) {
        if (!policy.can(actor, Permission.USERS_MANAGE)) throw new AccessDeniedException("No tiene permiso para administrar usuarios");
    }
}
