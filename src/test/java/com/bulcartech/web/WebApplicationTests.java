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

}
