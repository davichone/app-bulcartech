package com.bulcartech.web.security;

import com.bulcartech.web.controllers.UserRoleController;
import com.bulcartech.web.services.UserRoleManagementService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserAccessViewTest {
    @Test void rendersAccountsPasswordFormsAndAllSevenRolePermissionPanels() throws Exception {
        var service=mock(UserRoleManagementService.class);
        var roles=Arrays.stream(BusinessRole.values()).map(role ->
                new UserRoleManagementService.RoleOption((long)role.ordinal()+1,role.name(),role.getLabel())).toList();
        when(service.roles(any())).thenReturn(roles);
        when(service.users(any())).thenReturn(List.of(
                new UserRoleManagementService.UserRow(1L,"admin","Administrador",1L,true,true,null),
                new UserRoleManagementService.UserRow(2L,"operador","Secretaría",3L,false,true,"Ana Prueba")));
        when(service.accesses(any())).thenReturn(roles.stream().map(role -> {
            var definition=BusinessRole.valueOf(role.name());
            return new UserRoleManagementService.RoleAccess(role,
                    Arrays.stream(Permission.values()).filter(p -> p!=Permission.USERS_MANAGE)
                            .map(p -> new UserRoleManagementService.PermissionOption(p.name(),p.getLabel(),AccessPolicy.defaults(definition).contains(p))).toList(),
                    definition==BusinessRole.ADMIN);
        }).toList());
        var templates=new ClassLoaderTemplateResolver();
        templates.setPrefix("templates/"); templates.setSuffix(".html"); templates.setTemplateMode("HTML");
        var engine=new SpringTemplateEngine(); engine.setTemplateResolver(templates);
        var views=new ThymeleafViewResolver(); views.setTemplateEngine(engine); views.setCharacterEncoding("UTF-8");
        var mvc=MockMvcBuilders.standaloneSetup(new UserRoleController(service))
                .setControllerAdvice(new NavigationAdvice(new AccessPolicy())).setViewResolvers(views).build();
        String html=mvc.perform(get("/administracion/usuarios").principal(AccessPolicyTest.actor("ADMIN")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertTrue(html.contains("Crear cuenta del personal"));
        assertTrue(html.contains("/administracion/usuarios/crear"));
        assertTrue(html.contains("/administracion/usuarios/2/contrasena"));
        assertTrue(html.contains("/administracion/usuarios/2/estado"));
        for(int id=2;id<=7;id++) assertTrue(html.contains("/administracion/usuarios/roles/"+id+"/permisos"));
        assertFalse(html.contains("/administracion/usuarios/roles/1/permisos"));
        assertFalse(html.contains("name=\"permissions\" value=\"USERS_MANAGE\""));
        assertFalse(html.contains("DEVELOPER"));
        assertFalse(html.contains("JEFE_VENTAS"));
    }
}
