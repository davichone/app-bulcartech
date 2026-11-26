package com.bulcartech.web.services;

import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.repositories.RoleRepository;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.security.*;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.terceros.StaffIdentityService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserRoleManagementService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final AccessPolicy policy;
    private final SessionRegistry sessions;
    private final PasswordEncoder encoder;
    private final PasswordPolicy passwords;
    private final RolePermissionStore permissions;
    private final StaffIdentityService staff;

    public UserRoleManagementService(UserRepository users, RoleRepository roles, AccessPolicy policy,
            SessionRegistry sessions, PasswordEncoder encoder, PasswordPolicy passwords, RolePermissionStore permissions,
            StaffIdentityService staff) {
        this.users=users; this.roles=roles; this.policy=policy; this.sessions=sessions;
        this.encoder=encoder; this.passwords=passwords; this.permissions=permissions;
        this.staff = staff;
    }

    public record UserRow(Long id, String username, String roleName, Long roleId, boolean active, boolean editable,
                          String staffName) { }
    public record RoleOption(Long id, String name, String label) { }
    public record PermissionOption(String name, String label, boolean enabled) { }
    public record RoleAccess(RoleOption role, List<PermissionOption> permissions, boolean fixed) { }

    @Transactional(readOnly = true)
    public List<UserRow> users(Authentication actor) {
        requireAdministrator(actor);
        return users.findAllByOrderByUsernameAsc().stream().map(user -> {
            var role=user.getRole();
            return new UserRow(user.getId(), user.getUsername(), role==null ? "Sin rol asignado" :
                    BusinessRole.resolve(role.getNombre()).map(BusinessRole::getLabel).orElse("Rol retirado"),
                    role==null ? null : role.getId(), Boolean.TRUE.equals(user.getActivo()), true,
                    user.getEmpleado() == null ? null : user.getEmpleado().getPersona().getNombreMostrado());
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleOption> roles(Authentication actor) {
        requireAdministrator(actor);
        return roles.findAllByOrderByNombreAsc().stream()
                .filter(role -> BusinessRole.resolve(role.getNombre()).isPresent())
                .map(role -> new RoleOption(role.getId(), role.getNombre(), BusinessRole.resolve(role.getNombre()).orElseThrow().getLabel()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoleAccess> accesses(Authentication actor) {
        return roles(actor).stream().map(role -> {
            var definition=BusinessRole.resolve(role.name()).orElseThrow();
            var allowed=policy.forRole(definition);
            return new RoleAccess(role, Arrays.stream(Permission.values())
                    .filter(permission -> permission != Permission.USERS_MANAGE)
                    .map(permission -> new PermissionOption(permission.name(), permission.getLabel(), allowed.contains(permission))).toList(),
                    definition==BusinessRole.ADMIN);
        }).toList();
    }

    @Transactional
    public void create(String username, Long roleId, String password, String confirmation, String dni,
                       String staffName, Authentication actor) {
        requireAdministrator(actor);
        if (username==null || !username.matches("[a-zA-Z0-9._-]{3,50}"))
            throw new InventoryBusinessException("Use una cuenta de 3 a 50 letras, números, puntos o guiones");
        String normalized=username.toLowerCase(Locale.ROOT);
        if (users.existsByUsernameIgnoreCase(normalized)) throw new InventoryBusinessException("La cuenta ya existe");
        var role=operationalRole(roleId);
        passwords.validate(password, normalized);
        if (!Objects.equals(password, confirmation)) throw new InventoryBusinessException("Las contraseñas no coinciden");
        var user=new User();
        user.setEmpleado(staff.resolve(dni, staffName));
        user.setUsername(normalized); user.setRole(role); user.setActivo(true);
        user.setPasswordHash(encoder.encode(password));
        user.setCreatedAt(LocalDateTime.now()); user.setUpdatedAt(user.getCreatedAt());
        users.saveAndFlush(user);
    }

    public StaffIdentityService.Identity lookupStaff(String dni, Authentication actor) {
        requireAdministrator(actor);
        return staff.lookup(dni);
    }

    @Transactional
    public void assign(Long userId, Long roleId, Authentication actor) {
        requireAdministrator(actor);
        lockAdministrator(actor);
        var user=target(userId);
        var role=operationalRole(roleId);
        var next=BusinessRole.resolve(role.getNombre()).orElseThrow();
        if (user.getUsername().equalsIgnoreCase(actor.getName()) && next!=BusinessRole.ADMIN)
            throw new InventoryBusinessException("No puede quitarse su propio acceso de administrador");
        if (user.getRole()!=null && Objects.equals(user.getRole().getId(),roleId)) return;
        user.setRole(role); saveAndExpire(user);
    }

    @Transactional
    public void setActive(Long userId, boolean active, Authentication actor) {
        requireAdministrator(actor);
        lockAdministrator(actor);
        var user=target(userId);
        if (!active && user.getUsername().equalsIgnoreCase(actor.getName()))
            throw new InventoryBusinessException("No puede desactivar su propia cuenta");
        if (active && (user.getRole()==null || BusinessRole.resolve(user.getRole().getNombre()).isEmpty()))
            throw new InventoryBusinessException("Asigne un rol de la empresa antes de activar la cuenta");
        if (Objects.equals(user.getActivo(),active)) return;
        user.setActivo(active); saveAndExpire(user);
    }

    @Transactional
    public void resetPassword(Long userId, String password, String confirmation, Authentication actor) {
        requireAdministrator(actor);
        var user=target(userId);
        passwords.validate(password,user.getUsername());
        if (!Objects.equals(password,confirmation)) throw new InventoryBusinessException("Las contraseñas no coinciden");
        user.setPasswordHash(encoder.encode(password)); saveAndExpire(user);
    }

    @Transactional
    public void saveAccess(Long roleId, Collection<String> selected, Authentication actor) {
        requireAdministrator(actor);
        var role=operationalRole(roleId);
        var definition=BusinessRole.resolve(role.getNombre()).orElseThrow();
        if (definition==BusinessRole.ADMIN) throw new InventoryBusinessException("El administrador conserva el acceso completo");
        var allowed=EnumSet.noneOf(Permission.class);
        try { if(selected!=null) for(var value:selected) allowed.add(Permission.valueOf(value)); }
        catch(IllegalArgumentException exception) { throw new InventoryBusinessException("Permiso no válido"); }
        if(allowed.contains(Permission.USERS_MANAGE)) throw new InventoryBusinessException("Solo Administrador gestiona cuentas y accesos");
        requireView(allowed,Permission.SALES_WRITE,Permission.SALES_VIEW);
        requireView(allowed,Permission.SALES_SUPERVISE,Permission.SALES_VIEW);
        requireView(allowed,Permission.CLIENTS_MANAGE,Permission.CLIENTS_VIEW);
        requireView(allowed,Permission.SUPPLIERS_MANAGE,Permission.SUPPLIERS_VIEW);
        requireView(allowed,Permission.PURCHASES_MANAGE,Permission.PURCHASES_VIEW);
        requireView(allowed,Permission.PRODUCTION_RECORD,Permission.PRODUCTION_VIEW);
        requireView(allowed,Permission.EXTRACTION_RECORD,Permission.EXTRACTION_VIEW);
        requireView(allowed,Permission.FINANCE_MANAGE,Permission.FINANCE_VIEW);
        permissions.save(role.getId(),Set.copyOf(allowed));
        afterCommit(() -> {
            for(Object principal:sessions.getAllPrincipals())
                if(principal instanceof org.springframework.security.core.userdetails.UserDetails details &&
                    details.getAuthorities().stream().anyMatch(a -> BusinessRole.resolve(a.getAuthority()).orElse(null)==definition))
                    sessions.getAllSessions(principal,false).forEach(session -> session.expireNow());
        });
    }

    private void lockAdministrator(Authentication actor) {
        roles.lockAdministrator().orElseThrow();
        if (actor.getPrincipal() instanceof AuthenticatedUser principal) {
            var current=users.findByIdForUpdate(principal.getId()).orElseThrow(() -> new AccessDeniedException("Cuenta no disponible"));
            if (!Boolean.TRUE.equals(current.getActivo()) || current.getRole()==null ||
                    BusinessRole.resolve(current.getRole().getNombre()).orElse(null)!=BusinessRole.ADMIN)
                throw new AccessDeniedException("La cuenta ya no tiene acceso de administrador");
        }
    }

    private void requireView(Set<Permission> allowed,Permission action,Permission view) {
        if(allowed.contains(action) && !allowed.contains(view))
            throw new InventoryBusinessException("Para "+action.getLabel()+" también debe permitir: "+view.getLabel());
    }

    private Role operationalRole(Long roleId) {
        if(roleId==null || roleId<=0) throw new InventoryBusinessException("Seleccione un rol válido");
        var role=roles.findById(roleId).orElseThrow(() -> new InventoryBusinessException("El rol no existe"));
        if(BusinessRole.resolve(role.getNombre()).isEmpty()) throw new InventoryBusinessException("Seleccione un rol de la empresa");
        return role;
    }

    private User target(Long id) {
        if(id==null || id<=0) throw new InventoryBusinessException("Cuenta no válida");
        return users.findByIdForUpdate(id).orElseThrow(() -> new InventoryBusinessException("La cuenta no existe"));
    }

    private void saveAndExpire(User user) {
        user.setUpdatedAt(LocalDateTime.now()); users.saveAndFlush(user);
        afterCommit(() -> {
            for(Object principal:sessions.getAllPrincipals()) {
                boolean matches=principal instanceof AuthenticatedUser authenticated && Objects.equals(user.getId(),authenticated.getId());
                if(!matches && principal instanceof org.springframework.security.core.userdetails.UserDetails details)
                    matches=user.getUsername().equals(details.getUsername());
                if(matches) sessions.getAllSessions(principal,false).forEach(session -> session.expireNow());
            }
        });
    }

    private void afterCommit(Runnable action) {
        if(TransactionSynchronizationManager.isSynchronizationActive())
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { action.run(); }
            });
        else action.run();
    }

    private void requireAdministrator(Authentication actor) {
        if(!policy.hasRole(actor,BusinessRole.ADMIN)) throw new AccessDeniedException("Solo Administrador gestiona usuarios y accesos");
    }
}
