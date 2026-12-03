package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticación con token JWT y datos del usuario")
public record AuthResponseDTO(
        @Schema(description = "Token JWT firmado", example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqdWFucGVyZXoifQ.signature")
        String token,

        @Schema(description = "Tipo de token de autorización", example = "Bearer")
        String tokenType,

        @Schema(description = "Nombre de usuario autenticado", example = "juanperez")
        String username,

        @Schema(description = "Nombre completo del usuario", example = "Juan Pérez")
        String name,

        @Schema(description = "Correo electrónico del usuario", example = "juan.perez@example.com")
        String email,

        @Schema(description = "Tiempo de expiración del token en milisegundos", example = "86400000")
        long expiresIn
) {
}
