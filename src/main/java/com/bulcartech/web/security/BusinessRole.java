package com.bulcartech.web.security;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

public enum BusinessRole {
    ADMIN("Administrador — todos los módulos y usuarios"),
    GERENTE("Gerente — consulta general"),
    SECRETARIA("Secretaría comercial — ventas, clientes y pagos"),
    ALMACENERO("Almacén — productos, movimientos y ajustes"),
    PRODUCCION("Producción — registro de planta"),
    ASISTENTE_CANTERA("Cantera — registro de extracción");

    private final String label;
    BusinessRole(String label) { this.label = label; }
    public String getLabel() { return label; }

    public static String normalize(String name) {
        if (name == null) return "";
        String normalized = Normalizer.normalize(name.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toUpperCase(Locale.ROOT).replaceAll("[\\s-]+", "_");
        return normalized.startsWith("ROLE_") ? normalized.substring(5) : normalized;
    }

    public static Optional<BusinessRole> resolve(String name) {
        String normalized = switch (normalize(name)) {
            case "ADMINISTRADOR" -> "ADMIN";
            case "GERENCIA" -> "GERENTE";
            case "SECRETARIO", "VENDEDOR" -> "SECRETARIA";
            case "ENCARGADO_PLANTA", "ENCARGADO_DE_PLANTA",
                    "PERSONAL_PLANTA", "PERSONAL_DE_PLANTA", "JEFE_PRODUCCION", "JEFE_DE_PRODUCCION" -> "PRODUCCION";
            case "ASISTENTE_DE_CANTERA" -> "ASISTENTE_CANTERA";
            default -> normalize(name);
        };
        try { return Optional.of(valueOf(normalized)); }
        catch (IllegalArgumentException exception) { return Optional.empty(); }
    }
}
