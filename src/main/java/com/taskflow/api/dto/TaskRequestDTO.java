package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear o actualizar una tarea")
public record TaskRequestDTO(
        @Schema(description = "Título de la tarea", example = "Documentar API con OpenAPI", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El título de la tarea es obligatorio")
        @Size(max = 100, message = "El título de la tarea no puede superar los 100 caracteres")
        String title,

        @Schema(description = "Descripción detallada de la tarea", example = "Agregar anotaciones OpenAPI y habilitar Swagger UI", maxLength = 500, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "La descripción de la tarea es obligatoria")
        @Size(max = 500, message = "La descripción de la tarea no puede superar los 500 caracteres")
        String description
) {
}
