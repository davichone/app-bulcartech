package com.bulcartech.web.services;

import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.security.PasswordPolicy;
import com.bulcartech.web.security.AuthenticatedUser;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.LocalDateTime;

@Service
public class PasswordManagementService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final PasswordPolicy policy;
    private final SessionRegistry sessions;
    public PasswordManagementService(UserRepository users, PasswordEncoder encoder, PasswordPolicy policy, SessionRegistry sessions) {
        this.users=users; this.encoder=encoder; this.policy=policy; this.sessions=sessions;
    }

    @Transactional
    public void change(Authentication actor, String current, String next, String confirmation) {
        if (actor == null || !actor.isAuthenticated() || !(actor.getPrincipal() instanceof AuthenticatedUser principal))
            throw new AccessDeniedException("Debe iniciar sesión");
        var user=users.findByIdForUpdate(principal.getId()).orElseThrow(() -> new AccessDeniedException("Usuario no disponible"));
        if (!Boolean.TRUE.equals(user.getActivo())) throw new AccessDeniedException("Usuario no disponible");
        if (current == null || current.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72 || !encoder.matches(current,user.getPasswordHash()))
            throw new InventoryBusinessException("La contraseña actual no es correcta");
        policy.validate(next,user.getUsername());
        if (!next.equals(confirmation)) throw new InventoryBusinessException("Las contraseñas nuevas no coinciden");
        if (encoder.matches(next,user.getPasswordHash())) throw new InventoryBusinessException("La contraseña nueva debe ser diferente de la actual");
        user.setPasswordHash(encoder.encode(next)); user.setUpdatedAt(LocalDateTime.now()); users.saveAndFlush(user);
        Runnable expire=() -> {
            for (Object candidate:sessions.getAllPrincipals()) {
                if (candidate instanceof AuthenticatedUser u && user.getId().equals(u.getId()))
                    sessions.getAllSessions(candidate,false).forEach(session -> session.expireNow());
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive())
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { expire.run(); }
            });
        else expire.run();
    }
}
