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
    @Autowired private org.springframework.jdbc.core.JdbcTemplate jdbc;

    @ParameterizedTest
    @CsvSource({
        "desde,2026-10-01", "hasta,2026-10-30"
    })
    void extractionDateFiltersRenderWithEitherBound(String field, String date) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/extraccion/registros").param(field, date)
                        .with(user("cantera").roles("ASISTENTE_CANTERA")))
                .andExpect(status().isOk());
    }

    @Test
    void extractionDateRangeRendersInCurrentViewAndHistory() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        for (String history : new String[]{"true", "false"}) {
            mvc.perform(get("/extraccion/registros").param("desde", "2026-10-01")
                            .param("hasta", "2026-10-30").param("historial", history)
                            .with(user("cantera").roles("ASISTENTE_CANTERA")))
                    .andExpect(status().isOk());
        }
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void productUploadIsProtectedAndAppearsInBothCatalogs() throws Exception {
        jdbc.update("insert into general.unidades_medida(id,codigo,nombre) values (98002,'UND','Unidad')");
        jdbc.update("insert into inventario.categorias_producto(id,nombre,tipo,created_at) values (98002,'Bloques','producto_terminado',current_timestamp)");
        jdbc.update("insert into inventario.productos(id,codigo,nombre,categoria_id,unidad_medida_id,activo,created_at) values (98002,'BPHOTO','Bloque para fotografia',98002,98002,true,current_timestamp)");
        var mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(10, 10, java.awt.image.BufferedImage.TYPE_INT_RGB), "png", bytes);
        var file = new org.springframework.mock.web.MockMultipartFile("imagen", "foto.png", "image/png", bytes.toByteArray());
        mvc.perform(multipart("/inventario/productos/guardar").file(file).with(user("reader").roles("SECRETARIA")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(multipart("/inventario/productos/guardar").file(file).with(user("editor").roles("ADMIN")))
                .andExpect(status().isForbidden());
        mvc.perform(multipart("/inventario/productos/guardar").file(file)
                .param("id", "98002").param("codigo", "BPHOTO").param("nombre", "Bloque para fotografia")
                .param("categoriaId", "98002").param("unidadMedidaId", "98002").param("activo", "true")
                .with(user("editor").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/inventario/productos"));
        String token = jdbc.queryForObject("select token from inventario.producto_imagenes where producto_id=98002", String.class);
        String path = "/img/productos/cargadas/98002/" + token;
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().contentType("image/png"));
        for (String page : new String[]{"/inventario/productos", "/inventario/stock", "/inventario/productos/98002/editar"}) {
            String html = mvc.perform(get(page).with(user("editor").roles("ADMIN")))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            assertTrue(html.contains(path));
            if (page.endsWith("editar")) {
                assertTrue(html.contains("multipart/form-data"));
                assertTrue(html.contains("/js/product-photo-upload.js"));
            }
        }
        mvc.perform(multipart("/inventario/productos/guardar")
                .param("id", "98002").param("codigo", "BPHOTO").param("nombre", "Bloque actualizado")
                .param("categoriaId", "98002").param("unidadMedidaId", "98002").param("activo", "true")
                .with(user("editor").roles("ALMACENERO")).with(csrf()))
                .andExpect(redirectedUrl("/inventario/productos"));
        assertEquals("Bloque actualizado", jdbc.queryForObject("select nombre from inventario.productos where id=98002", String.class));
        assertEquals(token, jdbc.queryForObject("select token from inventario.producto_imagenes where producto_id=98002", String.class));
        mvc.perform(multipart("/inventario/productos/guardar").file(file)
                .param("id", "98002").param("codigo", "BPHOTO").param("nombre", "Bloque actualizado")
                .param("categoriaId", "98002").param("unidadMedidaId", "98002").param("activo", "true")
                .with(user("editor").roles("ALMACENERO")).with(csrf()))
                .andExpect(redirectedUrl("/inventario/productos"));
        String replacement = jdbc.queryForObject("select token from inventario.producto_imagenes where producto_id=98002", String.class);
        assertNotEquals(token, replacement);
        for (String page : new String[]{"/inventario/productos", "/inventario/stock"}) {
            String html = mvc.perform(get(page).with(user("editor").roles("ALMACENERO")))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            assertTrue(html.contains("/img/productos/cargadas/98002/" + replacement));
            assertTrue(html.contains("Bloque actualizado"));
        }
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void populatedStockRendersProductImageWithoutTemplateErrors() throws Exception {
        jdbc.update("insert into general.unidades_medida(id,codigo,nombre) values (98001,'UND','Unidad')");
        jdbc.update("insert into inventario.categorias_producto(id,nombre,tipo,created_at) values (98001,'Bloques','producto_terminado',current_timestamp)");
        jdbc.update("insert into inventario.productos(id,codigo,nombre,categoria_id,unidad_medida_id,activo,created_at) values (98001,'B14','Bloque de concreto de 14 cm',98001,98001,true,current_timestamp)");
        var result=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/stock").with(user("reader").roles("ADMIN")))
                .andExpect(status().isOk()).andReturn();
        assertTrue(result.getResponse().getContentAsString().contains("/img/productos/fotos/bloque-14.jpg"));
        var catalog=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/productos").with(user("reader").roles("ADMIN")))
                .andExpect(status().isOk()).andReturn();
        assertTrue(catalog.getResponse().getContentAsString().contains("/img/productos/fotos/bloque-14.jpg"));
    }
    @Autowired private WebApplicationContext context;
    @Autowired private RoleRepository roles;

    @ParameterizedTest
    @CsvSource({
        "SECRETARIA,/finanzas/caja-bancos", "SECRETARIA,/inventario/ajustes", "SECRETARIA,/inventario/transferencias",
        "SECRETARIA,/administracion/usuarios", "SECRETARIA,/produccion/registros", "SECRETARIA,/extraccion/registros",
        "ALMACENERO,/ventas", "ALMACENERO,/finanzas/gastos", "PRODUCCION,/extraccion/registros",
        "ASISTENTE_CANTERA,/produccion/registros", "SECRETARIA,/finanzas/caja-bancos", "USER,/inventario/stock",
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
        "ALMACENERO,/ventas/guardar", "PRODUCCION,/administracion/usuarios/1/rol",
        "SECRETARIA,/ventas/1/anular-confirmada"
    })
    void rejectsForgedPostRequestsEvenWithAValidCsrfToken(String role, String path) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(post(path).with(user("reader").roles(role)).with(csrf())).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @CsvSource({"SECRETARIA,/ventas", "ALMACENERO,/inventario/stock", "PRODUCCION,/produccion/registros",
        "ASISTENTE_CANTERA,/extraccion/registros", "USER,/sin-permisos", "ADMIN,/dashboard"})
    void authenticatedLoginPageRedirectsToTheRolesHome(String role, String path) throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/login").with(user("reader").roles(role))).andExpect(redirectedUrl(path));
    }

    @Test void roleCatalogIsCreatedWithoutCreatingAnyUser() {
        for (BusinessRole role : BusinessRole.values()) assertTrue(roles.findFirstByNombreIgnoreCase(role.name()).isPresent());
        assertEquals(0, context.getBean(com.bulcartech.web.repositories.UserRepository.class).count());
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void migratesPlantAccountsAndOffersOnlyTheSixCurrentRoles() {
        long production = roles.findFirstByNombreIgnoreCase("PRODUCCION").orElseThrow().getId();
        for (String name : new String[]{"ENCARGADO_PLANTA", "PERSONAL_PLANTA"}) {
            long legacy = jdbc.queryForObject(
                    "insert into seguridad.roles(nombre) values (?) returning id", Long.class, name);
            jdbc.update("""
                    insert into seguridad.usuarios(username, password_hash, activo, role_id, created_at, updated_at)
                    values (?, 'test-hash', true, ?, current_timestamp, current_timestamp)
                    """, name, legacy);
        }

        var initializer = context.getBean(com.bulcartech.web.config.RoleCatalogInitializer.class);
        initializer.run(null);
        initializer.run(null);

        assertEquals(2, jdbc.queryForObject("""
                select count(*) from seguridad.usuarios
                where username in ('ENCARGADO_PLANTA', 'PERSONAL_PLANTA')
                    and role_id = ? and password_hash = 'test-hash' and activo
                """, Integer.class, production));
        var manager = context.getBean(com.bulcartech.web.services.UserRoleManagementService.class);
        var admin = org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                "admin", "", org.springframework.security.core.authority.AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        assertEquals(6, manager.roles(admin).size());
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
