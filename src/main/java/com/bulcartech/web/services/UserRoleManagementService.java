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
import java.time.LocalDate;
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
    private final StaffIdentityService staff;

    public UserRoleManagementService(UserRepository users, RoleRepository roles, AccessPolicy policy,
            SessionRegistry sessions, PasswordEncoder encoder, PasswordPolicy passwords,
            StaffIdentityService staff) {
        this.users=users; this.roles=roles; this.policy=policy; this.sessions=sessions;
        this.encoder=encoder; this.passwords=passwords;
        this.staff = staff;
    }

    public record StaffProfile(String documentType, String documentNumber, String sex, String phone, String email,
                               String address, String district, String province, String department, String position,
                               LocalDate entryDate, LocalDate endDate, String contractType, boolean active) { }
    public record UserRow(Long id, String username, String roleName, Long roleId, boolean active, boolean editable,
                          String staffName, String staffSex, StaffProfile staffProfile) {
        public UserRow(Long id, String username, String roleName, Long roleId, boolean active, boolean editable,
                       String staffName) {
            this(id, username, roleName, roleId, active, editable, staffName, null, null);
        }
    }
    public record RoleOption(Long id, String name, String label) { }

    @Transactional(readOnly = true)
    public List<UserRow> users(Authentication actor) {
        requireAdministrator(actor);
        return users.findAllByOrderByUsernameAsc().stream().map(user -> {
            var role=user.getRole();
            var employee = user.getEmpleado();
            var person = employee == null ? null : employee.getPersona();
            return new UserRow(user.getId(), user.getUsername(), role==null ? "Sin rol asignado" :
                    BusinessRole.resolve(role.getNombre()).map(BusinessRole::getLabel).orElse("Rol retirado"),
                    role==null ? null : role.getId(), Boolean.TRUE.equals(user.getActivo()), true,
                    person == null ? null : person.getNombreMostrado(), person == null ? null : person.getSexo(),
                    employee == null || person == null ? null : new StaffProfile(person.getTipoDocumento(),
                            person.getNumeroDocumento(), person.getSexo(), person.getTelefono(), person.getEmail(),
                            person.getDireccion(), person.getDistrito(), person.getProvincia(), person.getDepartamento(),
                            employee.getCargo() == null ? null : employee.getCargo().getNombre(), employee.getFechaIngreso(),
                            employee.getFechaCese(), employee.getTipoContrato(), Boolean.TRUE.equals(employee.getActivo())));
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<RoleOption> roles(Authentication actor) {
        requireAdministrator(actor);
        return roles.findAllByOrderByNombreAsc().stream()
                .flatMap(role -> catalogRole(role).stream()
                        .map(definition -> new RoleOption(role.getId(), definition.name(), definition.getLabel())))
                .toList();
    }

    @Transactional
    public void create(String username, Long roleId, String password, String confirmation, String dni,
                       String staffName, String sexo, Authentication actor) {
        requireAdministrator(actor);
        if (username==null || !username.matches("[a-zA-Z0-9._-]{3,24}"))
            throw new InventoryBusinessException("Use una cuenta de 3 a 24 letras, números, puntos, guiones o guiones bajos");
        String normalized=username.toLowerCase(Locale.ROOT);
        if (users.existsByUsernameIgnoreCase(normalized)) throw new InventoryBusinessException("La cuenta ya existe");
        var role=operationalRole(roleId);
        passwords.validate(password, normalized);
        if (!Objects.equals(password, confirmation)) throw new InventoryBusinessException("Las contraseñas no coinciden");
        if (sexo == null || !Set.of("MASCULINO", "FEMENINO").contains(sexo))
            throw new InventoryBusinessException("Seleccione Masculino o Femenino");
        var user=new User();
        user.setEmpleado(staff.resolve(dni, staffName, sexo));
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
    public void delete(Long userId, Authentication actor) {
        requireAdministrator(actor);
        lockAdministrator(actor);
        var user=target(userId);
        if (user.getUsername().equalsIgnoreCase(actor.getName()))
            throw new InventoryBusinessException("No puede eliminar su propia cuenta de administrador");
        Long deletedId = user.getId();
        String deletedUsername = user.getUsername();
        users.delete(user);
        users.flush();
        afterCommit(() -> expireSessions(deletedId, deletedUsername));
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

    private Role operationalRole(Long roleId) {
        if(roleId==null || roleId<=0) throw new InventoryBusinessException("Seleccione un rol válido");
        var role=roles.findById(roleId).orElseThrow(() -> new InventoryBusinessException("El rol no existe"));
        if(catalogRole(role).isEmpty()) throw new InventoryBusinessException("Seleccione un rol de la empresa");
        return role;
    }

    private Optional<BusinessRole> catalogRole(Role role) {
        return BusinessRole.resolve(role.getNombre())
                .filter(definition -> definition.name().equalsIgnoreCase(role.getNombre()));
    }

    private User target(Long id) {
        if(id==null || id<=0) throw new InventoryBusinessException("Cuenta no válida");
        return users.findByIdForUpdate(id).orElseThrow(() -> new InventoryBusinessException("La cuenta no existe"));
    }

    private void saveAndExpire(User user) {
        user.setUpdatedAt(LocalDateTime.now()); users.saveAndFlush(user);
        Long userId = user.getId();
        String username = user.getUsername();
        afterCommit(() -> expireSessions(userId, username));
    }

    private void expireSessions(Long userId, String username) {
        for(Object principal:sessions.getAllPrincipals()) {
            boolean matches=principal instanceof AuthenticatedUser authenticated && Objects.equals(userId,authenticated.getId());
            if(!matches && principal instanceof org.springframework.security.core.userdetails.UserDetails details)
                matches=username.equals(details.getUsername());
            if(matches) sessions.getAllSessions(principal,false).forEach(session -> session.expireNow());
        }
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
