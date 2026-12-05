package com.bulcartech.web.services.terceros;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class FactilizaClient {
    private final RestClient restClient;
    private final String apiKey;

    @Autowired
    public FactilizaClient(@Value("${factiliza.base-url}") String baseUrl,
                           @Value("${factiliza.api-key:}") String apiKey) {
        this(RestClient.builder(), baseUrl, apiKey);
    }

    FactilizaClient(RestClient.Builder builder, String baseUrl, String apiKey) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public DatosDocumento consultar(String tipo, String numero) {
        boolean ce = "CE".equals(tipo);
        Respuesta response = restClient.get()
                .uri("/{tipo}/info/{numero}", ce ? "cee" : tipo.toLowerCase(Locale.ROOT), numero)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve().body(Respuesta.class);
        if (response == null || !response.exitosa(ce) || response.data() == null) {
            throw new IllegalStateException("Factiliza no encontró información para ese " + tipo + ".");
        }
        var datos = response.data();
        String nombre = datos.nombre();
        if (ce && (nombre == null || nombre.isBlank())) {
            nombre = Stream.of(datos.nombres(), datos.apellidoPaterno(), datos.apellidoMaterno())
                    .filter(Objects::nonNull).map(String::strip).filter(part -> !part.isEmpty())
                    .collect(Collectors.joining(" "));
        }
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalStateException("Factiliza no encontró información para ese " + tipo + ".");
        }
        return new DatosDocumento(nombre, datos.direccion(), datos.departamento(), datos.provincia(),
                datos.distrito(), datos.ubigeo(), datos.sexo());
    }

    private String requireApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("La consulta de documentos no está configurada en el servidor.");
        }
        return apiKey;
    }

    private record Respuesta(Boolean success, Integer status, DatosFactiliza data) {
        boolean exitosa(boolean ce) {
            return Boolean.TRUE.equals(success) || (ce && success == null && Integer.valueOf(200).equals(status));
        }
    }

    private record DatosFactiliza(
            @JsonProperty("nombre_completo") @JsonAlias("nombre_o_razon_social") String nombre,
            String nombres,
            @JsonProperty("apellido_paterno") String apellidoPaterno,
            @JsonProperty("apellido_materno") String apellidoMaterno,
            String direccion,
            String departamento,
            String provincia,
            String distrito,
            @JsonProperty("ubigeo_sunat") String ubigeo,
            String sexo) {}

    public record DatosDocumento(String nombre, String direccion, String departamento, String provincia,
                                 String distrito, String ubigeo, String sexo) {}
}
