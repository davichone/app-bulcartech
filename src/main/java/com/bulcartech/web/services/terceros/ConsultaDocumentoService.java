package com.bulcartech.web.services.terceros;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ConsultaDocumentoService {
    private final FactilizaClient factilizaClient;

    public ResultadoConsulta consultar(String tipo, String numero) {
        if (tipo == null || numero == null) {
            throw new IllegalArgumentException("Indique el tipo y número de documento.");
        }
        String normalizedType = tipo.trim().toUpperCase(Locale.ROOT);
        String normalizedNumber = numero.trim();
        switch (normalizedType) {
            case "DNI" -> {
                if (!normalizedNumber.matches("\\d{8}")) {
                    throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
                }
            }
            case "RUC" -> {
                if (!normalizedNumber.matches("\\d{11}")) {
                    throw new IllegalArgumentException("El RUC debe tener 11 dígitos.");
                }
            }
            case "CE" -> {
                if (!normalizedNumber.matches("[0-9]{9}")) {
                    throw new IllegalArgumentException("El carné de extranjería debe tener 9 dígitos.");
                }
            }
            default -> throw new IllegalArgumentException("Solo se pueden consultar documentos DNI, RUC o CE.");
        }
        var datos = factilizaClient.consultar(normalizedType, normalizedNumber);
        return new ResultadoConsulta(normalizedType, datos.nombre(), datos.direccion(),
                datos.departamento(), datos.provincia(), datos.distrito(), datos.ubigeo(), datos.sexo());
    }

    public record ResultadoConsulta(String tipo, String nombre, String direccion,
                                    String departamento, String provincia, String distrito, String ubigeo,
                                    @JsonIgnore String sexo) {}
}
