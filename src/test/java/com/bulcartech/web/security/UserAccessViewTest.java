package com.bulcartech.web.security;

import com.bulcartech.web.controllers.LoginController;
import com.bulcartech.web.controllers.UserRoleController;
import com.bulcartech.web.services.UserService;
import com.bulcartech.web.services.UserRoleManagementService;
import nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import java.util.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserAccessViewTest {
    @Test void rendersAccountsAndPasswordFormsWithoutRolePermissionEditor() throws Exception {
        var service=mock(UserRoleManagementService.class);
        var roles=Arrays.stream(BusinessRole.values()).map(role ->
                new UserRoleManagementService.RoleOption((long)role.ordinal()+1,role.name(),role.getLabel())).toList();
        when(service.roles(any())).thenReturn(roles);
        when(service.users(any())).thenReturn(List.of(
                new UserRoleManagementService.UserRow(1L,"admin","Administrador",1L,true,true,null),
                new UserRoleManagementService.UserRow(2L,"operador","Secretaría",3L,false,true,"Ana Prueba")));
        var mvc=MockMvcBuilders.standaloneSetup(new UserRoleController(service))
                .setControllerAdvice(new NavigationAdvice(new AccessPolicy())).setViewResolvers(views()).build();
        String html=mvc.perform(get("/administracion/usuarios").principal(AccessPolicyTest.actor("ADMIN"))
                        .flashAttr("success", "Cuenta activada").flashAttr("error", "Revisa <datos>"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("Crear cuenta del personal"));
        assertTrue(html.contains("/administracion/usuarios/crear"));
        assertTrue(html.contains("/administracion/usuarios/2/contrasena"));
        assertTrue(html.contains("/administracion/usuarios/2/estado"));
        assertTrue(html.contains("Asistente de cantera"));
        assertFalse(html.contains("Vistas y acciones por rol"));
        assertFalse(html.contains("/permisos"));
        assertFalse(html.contains("DEVELOPER"));
        assertFalse(html.contains("JEFE_VENTAS"));
        assertFalse(html.contains("Una contraseña segura"));
        assertTrue(html.contains("maxlength=\"12\""));
        assertTrue(html.contains("maxlength=\"24\""));
        assertTrue(html.contains("app-notification--success"));
        assertTrue(html.contains("role=\"status\">Cuenta activada"));
        assertTrue(html.contains("app-notification--error"));
        assertTrue(html.contains("role=\"alert\">Revisa &lt;datos&gt;"));
        assertFalse(html.contains("alert alert-success"));
        mvc.perform(post("/administracion/usuarios/roles/2/permisos")
                .principal(AccessPolicyTest.actor("ADMIN"))).andExpect(status().isNotFound());
    }

    @Test void rejectsOverlongOrMismatchedPasswordsBeforeCreatingTheAccount() throws Exception {
        var service = mock(UserRoleManagementService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new UserRoleController(service)).build();
        for (String[] credentials : new String[][]{
                {"Roca!Luna82Firme7", "Roca!Luna82Firme7", "password", PasswordPolicy.MAX_LENGTH_MESSAGE},
                {"Roca!82", "Luna!23", "confirmation", "Las contraseñas no coinciden"}
        }) {
            var response = mvc.perform(post("/administracion/usuarios/crear")
                            .principal(AccessPolicyTest.actor("ADMIN"))
                            .param("dni", "12345678").param("staffName", "Ana Prueba")
                            .param("username", "operador").param("roleId", "2")
                            .param("password", credentials[0]).param("confirmation", credentials[1]))
                    .andExpect(status().is3xxRedirection()).andReturn();
            var errors = (Map<?, ?>) response.getFlashMap().get("createErrors");
            assertNotNull(errors);
            assertEquals(credentials[3], errors.get(credentials[2]));
        }
        verifyNoInteractions(service);
    }

    @Test void displaysLoginMessagesInTheSameNotificationStack() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new LoginController(mock(UserService.class), new AccessPolicy()))
                .setViewResolvers(views()).build();
        String html = mvc.perform(get("/login").param("formExpired", ""))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("app-notification--warning"));
        assertTrue(html.contains("Ingresa tus datos de nuevo."));
        assertTrue(html.contains("data-dismiss-notification"));
        assertFalse(html.contains("alert alert-warning"));
    }

    private ThymeleafViewResolver views() {
        var templates = new ClassLoaderTemplateResolver();
        templates.setPrefix("templates/");
        templates.setSuffix(".html");
        templates.setTemplateMode("HTML");
        templates.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templates);
        engine.addDialect(new LayoutDialect());
        var views = new ThymeleafViewResolver();
        views.setTemplateEngine(engine);
        views.setCharacterEncoding("UTF-8");
        return views;
    }
}
