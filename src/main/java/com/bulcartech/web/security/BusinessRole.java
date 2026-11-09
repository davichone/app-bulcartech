package com.bulcartech.web.security;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

public enum BusinessRole {
    ADMIN("Administrador"), GERENTE("Gerente"), SECRETARIA("Secretaría"),
    ALMACENERO("Almacenero"), ENCARGADO_PLANTA("Encargado de planta"),
    PERSONAL_PLANTA("Personal de planta"), ASISTENTE_CANTERA("Asistente de cantera");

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
            case "ENCARGADO_DE_PLANTA" -> "ENCARGADO_PLANTA";
            case "PERSONAL_DE_PLANTA" -> "PERSONAL_PLANTA";
            case "ASISTENTE_DE_CANTERA" -> "ASISTENTE_CANTERA";
            default -> normalize(name);
        };
        try { return Optional.of(valueOf(normalized)); }
        catch (IllegalArgumentException exception) { return Optional.empty(); }
    }
}
