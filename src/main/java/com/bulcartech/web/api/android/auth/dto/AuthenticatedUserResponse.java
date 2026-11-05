package com.bulcartech.web.api.android.auth.dto;

public record AuthenticatedUserResponse(
        Long id,
        String username,
        String role,
        Long empleadoId,
        String nombre
) {
}
