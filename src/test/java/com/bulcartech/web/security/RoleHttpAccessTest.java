package com.bulcartech.web.security;

import com.bulcartech.web.repositories.RoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class RoleHttpAccessTest {
    @Autowired private WebApplicationContext context;
    @Autowired private RoleRepository roles;

    @ParameterizedTest
    @CsvSource({
        "SECRETARIA,/finanzas/caja-bancos", "SECRETARIA,/inventario/ajustes", "SECRETARIA,/inventario/transferencias",
        "SECRETARIA,/administracion/usuarios", "SECRETARIA,/produccion/registros", "SECRETARIA,/extraccion/registros",
        "ALMACENERO,/ventas", "ALMACENERO,/finanzas/gastos", "PERSONAL_PLANTA,/extraccion/registros",
        "ASISTENTE_CANTERA,/produccion/registros", "JEFE_VENTAS,/finanzas/caja-bancos", "USER,/inventario/stock",
        "UNKNOWN,/inventario/stock", "ADMINISTRACION,/administracion/usuarios"
    })
    void rejectsDirectUrlsOutsideTheRole(String role, String path) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get(path).with(user("reader").roles(role))).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({
        "SECRETARIA,/inventario/ajustes/guardar", "SECRETARIA,/inventario/transferencias/guardar",
        "GERENTE,/produccion/registros/guardar", "GERENTE,/extraccion/registros/guardar",
        "ALMACENERO,/ventas/guardar", "PERSONAL_PLANTA,/administracion/usuarios/1/rol",
        "SECRETARIA,/ventas/1/anular-confirmada"
    })
    void rejectsForgedPostRequestsEvenWithAValidCsrfToken(String role, String path) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(post(path).with(user("reader").roles(role)).with(csrf())).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({"SECRETARIA,/ventas", "ALMACENERO,/inventario/stock", "PERSONAL_PLANTA,/produccion/registros",
        "ASISTENTE_CANTERA,/extraccion/registros", "USER,/sin-permisos", "ADMIN,/dashboard"})
    void authenticatedLoginPageRedirectsToTheRolesHome(String role, String path) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/login").with(user("reader").roles(role))).andExpect(redirectedUrl(path));
    }

    @Test void roleCatalogIsCreatedWithoutCreatingAnyUser() {
        for (BusinessRole role : BusinessRole.values()) assertTrue(roles.findFirstByNombreIgnoreCase(role.name()).isPresent());
        assertEquals(0, context.getBean(com.bulcartech.web.repositories.UserRepository.class).count());
    }

    @Test void administratorsCanOpenTheUserRoleScreen() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/administracion/usuarios").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("seguridad/usuarios"));
    }

    @Test void secretaryNavigationDoesNotExposeWarehouseMutationsOrFinance() throws Exception {
        var result = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/stock").with(user("secretaria").roles("SECRETARIA")))
                .andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString();
        assertFalse(html.contains("href=\"/finanzas/caja-bancos\""));
        assertFalse(html.contains("href=\"/inventario/ajustes\""));
        assertFalse(html.contains("href=\"/administracion/usuarios\""));
        assertFalse(html.contains("Administrar productos"));
        assertTrue(html.contains("href=\"/clientes\""));
    }

    @Test void managementCanConsultSalesWithoutSeeingTheCreateForm() throws Exception {
        var result = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/ventas").with(user("gerente").roles("GERENTE")))
                .andExpect(status().isOk()).andReturn();
        assertFalse(result.getResponse().getContentAsString().contains("id=\"createSaleModal\""));
    }
}
