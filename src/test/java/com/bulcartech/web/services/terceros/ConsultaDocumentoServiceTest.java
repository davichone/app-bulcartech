package com.bulcartech.web.services.terceros;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ConsultaDocumentoServiceTest {
    @Test
    void consultsCeWithLeadingZerosAndBuildsTheFullName() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var service = new ConsultaDocumentoService(new FactilizaClient(builder, "https://example.test/v1", "test"));
        server.expect(requestTo("https://example.test/v1/cee/info/000123456"))
                .andRespond(withSuccess("""
                        {"status":200,"data":{"nombres":"Ana María","apellido_paterno":"Pérez","apellido_materno":"López"}}
                        """, MediaType.APPLICATION_JSON));

        for (String invalidCe : new String[]{"00123456", "0000123456", "A00123456"}) {
            assertThrows(IllegalArgumentException.class, () -> service.consultar("CE", invalidCe));
        }
        var result = service.consultar("CE", "000123456");
        assertEquals("CE", result.tipo());
        assertEquals("Ana María Pérez López", result.nombre());
        server.verify();
    }
}
