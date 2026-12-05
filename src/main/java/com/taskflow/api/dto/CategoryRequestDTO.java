package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties("id")
@Schema(description = "Datos para crear o actualizar una categoría")
public record CategoryRequestDTO(
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
        @Schema(description = "Nombre único de la categoría", example = "Trabajo", maxLength = 50)
        String name,
        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        @Schema(description = "Descripción opcional de la categoría", example = "gei el que lo lea",
                maxLength = 255)
        String description
) {
}
