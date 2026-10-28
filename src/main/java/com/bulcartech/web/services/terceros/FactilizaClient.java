package com.bulcartech.web.services.terceros;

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

    public String consultarDni(String numero) {
        DniResponse response = restClient.get()
                .uri("/dni/info/{numero}", numero)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve().body(DniResponse.class);
        if (response == null || !response.success() || response.data() == null
                || response.data().nombreCompleto() == null || response.data().nombreCompleto().isBlank()) {
            throw new IllegalStateException("Factiliza no encontró información para ese DNI.");
        }
        return response.data().nombreCompleto();
    }

    public String consultarRuc(String numero) {
        RucResponse response = restClient.get()
                .uri("/ruc/info/{numero}", numero)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve().body(RucResponse.class);
        if (response == null || !response.success() || response.data() == null
                || response.data().razonSocial() == null || response.data().razonSocial().isBlank()) {
            throw new IllegalStateException("Factiliza no encontró información para ese RUC.");
        }
        return response.data().razonSocial();
    }

    private String requireApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("La consulta de documentos no está configurada en el servidor.");
        }
        return apiKey;
    }

    private record DniResponse(boolean success, DniData data) {}
    private record DniData(@JsonProperty("nombre_completo") String nombreCompleto) {}
    private record RucResponse(boolean success, RucData data) {}
    private record RucData(@JsonProperty("nombre_o_razon_social") String razonSocial) {}
}
