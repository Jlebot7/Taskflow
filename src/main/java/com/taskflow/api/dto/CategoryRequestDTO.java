package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear o actualizar una categoría")
public record CategoryRequestDTO(
        @Schema(description = "Nombre único de la categoría", example = "Trabajo", maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(max = 50, message = "El nombre de la categoría no puede superar los 50 caracteres")
        String name,

        @Schema(description = "Descripción opcional de la categoría", example = "Tareas relacionadas con proyectos laborales", maxLength = 100)
        @Size(max = 100, message = "La descripción de la categoría no puede superar los 100 caracteres")
        String description
) {
}
