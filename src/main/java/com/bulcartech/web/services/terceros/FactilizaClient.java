package com.bulcartech.web.services.terceros;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FactilizaClient {
    private final RestClient restClient;
    private final String apiKey;

    public FactilizaClient(@Value("${factiliza.base-url}") String baseUrl,
                           @Value("${factiliza.api-key:}") String apiKey) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public DatosDocumento consultar(String tipo, String numero) {
        Respuesta response = restClient.get()
                .uri("/{tipo}/info/{numero}", tipo.toLowerCase(java.util.Locale.ROOT), numero)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve().body(Respuesta.class);
        if (response == null || !response.success() || response.data() == null
                || response.data().nombre() == null || response.data().nombre().isBlank()) {
            throw new IllegalStateException("Factiliza no encontró información para ese " + tipo + ".");
        }
        return response.data();
    }

    private String requireApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("La consulta de documentos no está configurada en el servidor.");
        }
        return apiKey;
    }

    private record Respuesta(boolean success, DatosDocumento data) {}

    public record DatosDocumento(
            @JsonProperty("nombre_completo") @JsonAlias("nombre_o_razon_social") String nombre,
            String direccion,
            String departamento,
            String provincia,
            String distrito,
            @JsonProperty("ubigeo_sunat") String ubigeo) {}
}
