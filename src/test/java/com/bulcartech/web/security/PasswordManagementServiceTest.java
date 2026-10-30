package com.bulcartech.web.security;

import com.bulcartech.web.entities.seguridad.User;
import com.bulcartech.web.entities.seguridad.Role;
import com.bulcartech.web.repositories.UserRepository;
import com.bulcartech.web.services.PasswordManagementService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordManagementServiceTest {
    @Test void changesOnlyPasswordAndExpiresSessionsAfterSuccess() {
        var users=mock(UserRepository.class); var encoder=new BCryptPasswordEncoder(); var sessions=new SessionRegistryImpl();
        var user=new User(); user.setId(7L); user.setUsername("operador"); user.setActivo(true); var role=new Role(); user.setRole(role);
        user.setPasswordHash(encoder.encode("Anterior!Luna82Z"));
        when(users.findByIdForUpdate(7L)).thenReturn(Optional.of(user));
        var principal=new AuthenticatedUser(7L,"operador",user.getPasswordHash(),"SECRETARIA",true);
        var actor=UsernamePasswordAuthenticationToken.authenticated(principal,null,principal.getAuthorities());
        sessions.registerNewSession("existing-session",principal);
        var service=new PasswordManagementService(users,encoder,new PasswordPolicy(),sessions);
        assertThrows(InventoryBusinessException.class,()->service.change(actor,"incorrecta","Roca!Luna82Firme7","Roca!Luna82Firme7"));
        assertThrows(InventoryBusinessException.class,()->service.change(actor,"Anterior!Luna82Z","123","123"));
        assertThrows(InventoryBusinessException.class,()->service.change(actor,"Anterior!Luna82Z","Roca!Luna82Firme7","diferente"));
        assertThrows(InventoryBusinessException.class,()->service.change(actor,"Anterior!Luna82Z","Anterior!Luna82Z","Anterior!Luna82Z"));
        verify(users,never()).saveAndFlush(any());
        service.change(actor,"Anterior!Luna82Z","Roca!Luna82Firme7","Roca!Luna82Firme7");
        assertTrue(encoder.matches("Roca!Luna82Firme7",user.getPasswordHash()));
        assertSame(role,user.getRole()); assertTrue(user.getActivo());
        assertTrue(sessions.getSessionInformation("existing-session").isExpired());
    }
}
