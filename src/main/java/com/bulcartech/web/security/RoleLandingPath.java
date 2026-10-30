package com.bulcartech.web.security;

public final class RoleLandingPath {

    private RoleLandingPath() {
    }

    public static String forRole(String role) {
        return switch (role) {
            case "GERENTE", "VENTAS" -> "/dashboard";
            case "PRODUCCION" -> "/produccion/registros";
            case "EXTRACCION" -> "/extraccion/registros";
            default -> "/acceso-denegado";
        };
    }
}
