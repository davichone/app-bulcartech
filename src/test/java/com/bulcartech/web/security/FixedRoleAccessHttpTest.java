package com.bulcartech.web.security;

import com.bulcartech.web.config.SecurityConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = FixedRoleAccessHttpTest.Configuration.class)
@WebAppConfiguration
class FixedRoleAccessHttpTest {
    @Autowired WebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach void setup() {
        mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test void onlyAdministratorCanOpenAccountsAndSubmitEveryManagementAction() throws Exception {
        for(String role:List.of("GERENTE","SECRETARIA","ALMACENERO","PERSONAL_PLANTA","ENCARGADO_PLANTA","ASISTENTE_CANTERA")) {
            mvc.perform(get("/administracion/usuarios").with(user("personal").roles(role))).andExpect(status().isForbidden());
            for(String path:List.of("/crear","/1/rol","/1/estado","/1/contrasena","/roles/1/permisos"))
                mvc.perform(post("/administracion/usuarios"+path).with(user("personal").roles(role)).with(csrf())).andExpect(status().isForbidden());
        }
        mvc.perform(get("/administracion/usuarios").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
        mvc.perform(post("/administracion/usuarios/crear").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(post("/administracion/usuarios/crear").with(user("admin").roles("ADMIN")).with(csrf())).andExpect(status().isOk());
    }

    @Test void managerCanReadFinanceButCannotPostOrOpenEditForms() throws Exception {
        mvc.perform(get("/finanzas/caja-bancos").with(user("gerente").roles("GERENTE"))).andExpect(status().isOk());
        mvc.perform(post("/finanzas/caja-bancos/movimiento").with(user("gerente").roles("GERENTE")).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/finanzas/gastos/1/editar").with(user("gerente").roles("GERENTE"))).andExpect(status().isForbidden());
    }

    @Test void secretaryCanRecordSalesAndAccessStockWithFixedPermissions() throws Exception {
        var secretary = user("secretaria").roles("SECRETARIA");
        mvc.perform(get("/ventas").with(secretary)).andExpect(status().isOk());
        mvc.perform(post("/ventas/guardar").with(secretary).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/inventario/stock").with(secretary)).andExpect(status().isOk());
    }

    @Test void secretaryCannotOpenFinanceOrManageAccounts() throws Exception {
        mvc.perform(get("/finanzas/caja-bancos").with(user("secretaria").roles("SECRETARIA"))).andExpect(status().isForbidden());
        mvc.perform(get("/administracion/usuarios").with(user("secretaria").roles("SECRETARIA"))).andExpect(status().isForbidden());
    }

    @org.springframework.context.annotation.Configuration
    @EnableWebMvc
    @Import(SecurityConfig.class)
    static class Configuration {
        @Bean AccessPolicy policy() { return new AccessPolicy(); }
        @Bean LoginSuccessHandler success() { return mock(LoginSuccessHandler.class); }
        @Bean LoginRateLimitFilter rateLimit() { return new LoginRateLimitFilter(mock(LoginAttemptService.class)); }
        @Bean Endpoints endpoints() { return new Endpoints(); }
        @Bean UserDetailsService userDetailsService() { return name -> { throw new org.springframework.security.core.userdetails.UsernameNotFoundException(name); }; }
    }

    @RestController
    static class Endpoints {
        @RequestMapping({"/administracion/usuarios", "/administracion/usuarios/**", "/ventas", "/ventas/**", "/inventario/stock", "/finanzas/**"})
        String ok() { return "ok"; }
    }
}
