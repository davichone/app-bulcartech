package com.bulcartech.web.services.terceros;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConsultaDocumentoService {
    private final FactilizaClient factilizaClient;

    public ResultadoConsulta consultar(String tipo, String numero) {
        if (tipo == null || numero == null) {
            throw new IllegalArgumentException("Indique el tipo y número de documento.");
        }
        String normalizedType = tipo.trim().toUpperCase();
        String normalizedNumber = numero.trim();
        return switch (normalizedType) {
            case "DNI" -> {
                if (!normalizedNumber.matches("\\d{8}")) {
                    throw new IllegalArgumentException("El DNI debe tener 8 dígitos.");
                }
                yield new ResultadoConsulta("DNI", factilizaClient.consultarDni(normalizedNumber));
            }
            case "RUC" -> {
                if (!normalizedNumber.matches("\\d{11}")) {
                    throw new IllegalArgumentException("El RUC debe tener 11 dígitos.");
                }
                yield new ResultadoConsulta("RUC", factilizaClient.consultarRuc(normalizedNumber));
            }
            default -> throw new IllegalArgumentException("Solo se pueden consultar documentos DNI o RUC.");
        };
    }

    public record ResultadoConsulta(String tipo, String nombre) {}
}
