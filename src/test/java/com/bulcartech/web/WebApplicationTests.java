package com.bulcartech.web;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class WebApplicationTests {

    @Autowired
    private WebApplicationContext context;

	@Test
	void contextLoads() {
		assertInstanceOf(ch.qos.logback.classic.LoggerContext.class, org.slf4j.LoggerFactory.getILoggerFactory());
	}

    @Test
    void anonymousUsersCannotDownloadInventory() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/stock/exportar.xlsx"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void stockScreenRendersWithTheExcelLink() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/stock").with(user("reader").roles("ALMACENERO")))
                .andExpect(status().isOk())
                .andExpect(view().name("inventario/stock"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Exportar Excel")));
    }

    @Test
    void kardexScreenExecutesTheRealRepositoryQueryAndRenders() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/kardex").param("search", " arena ").param("page", "-1")
                        .with(user("reader").roles("ALMACENERO")))
                .andExpect(status().isOk())
                .andExpect(view().name("inventario/kardex"));
    }

    @Test
    void authenticatedUserCanDownloadAValidWorkbook() throws Exception {
        var result = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/stock/exportar.xlsx").with(user("reader").roles("ALMACENERO")))
                .andExpect(status().isOk()).andReturn();
        try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(result.getResponse().getContentAsByteArray()))) {
            assertEquals("Stock", workbook.getSheetAt(0).getSheetName());
        }
    }

    @Test
    void academicHealthEndpointIsPublic() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void webhookUsesSignatureValidationWithoutRequiringLoginOrCsrfToken() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(post("/api/pagos/webhook").param("type", "payment").param("data.id", "1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void paymentReturnPageIsPublic() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/pagos/pendiente"))
                .andExpect(status().isOk())
                .andExpect(view().name("pagos/pendiente"));
    }

    @Test
    void paymentHistoryRendersWithTheActualRepository() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/ventas/pagos-pasarela").with(user("reader").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("ventas/pagos-pasarela"));
    }

    @Test
    void loginRendersLabelsPasswordToggleAndCsrfToken() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"togglePassword\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("autocomplete=\"username\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void malformedDniReturnsAFieldErrorWithoutSavingTheClient() throws Exception {
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(post("/clientes/guardar").with(user("reader").roles("ADMIN")).with(csrf())
                        .param("tipoPersona", "NATURAL").param("tipoDocumento", "DNI")
                        .param("numeroDocumento", "123").param("nombreCompleto", "Ana Pérez"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "numeroDocumento"));
    }

    @Test
    void serverValidationRulesArePublishedForDynamicInputs() throws Exception {
        var result = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/inventario/stock").with(user("reader").roles("ADMIN")))
                .andExpect(status().isOk()).andReturn();
        var rules = (java.util.Map<?, ?>) result.getModelAndView().getModel().get("formValidation");
        var production = (java.util.Map<?, ?>) rules.get("ProduccionForm");
        var hours = (java.util.Map<?, ?>) production.get("horas");
        assertEquals("24", hours.get("max"));
        var sale = (java.util.Map<?, ?>) rules.get("VentaForm");
        assertTrue(sale.containsKey("detalles[].cantidad"));
        assertTrue(result.getResponse().getContentAsString().contains("/js/form-validation.js"));
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    void saleWithProductsRendersUnitSpecificQuantityRules() throws Exception {
        var unit = new com.bulcartech.web.entities.general.UnidadMedida(); unit.setCodigo("UND"); unit.setNombre("Unidad");
        context.getBean(com.bulcartech.web.repositories.UnidadMedidaRepository.class).saveAndFlush(unit);
        var category = new com.bulcartech.web.entities.inventario.CategoriaProducto();
        category.setNombre("Bloques prueba"); category.setTipo("producto_terminado"); category.setCreatedAt(java.time.LocalDateTime.now());
        context.getBean(com.bulcartech.web.repositories.CategoriaProductoRepository.class).saveAndFlush(category);
        var product = new com.bulcartech.web.entities.inventario.Producto(); product.setCodigo("TEST-UND"); product.setNombre("Bloque prueba");
        product.setCategoria(category); product.setUnidadMedida(unit);
        context.getBean(com.bulcartech.web.repositories.ProductoRepository.class).saveAndFlush(product);
        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(get("/ventas").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data-quantity-step=\"1\"")));
    }

}
