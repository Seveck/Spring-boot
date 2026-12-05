package com.taskflow.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties("id")
@Schema(description = "Datos para crear o actualizar una tarea")
public record TaskRequestDTO(
        @NotBlank(message = "El título de la tarea no puede estar vacío")
        @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres")
        @Schema(description = "Título descriptivo de la tarea", example = "Preparar informe semanal",
                maxLength = 100)
        String title,
        @NotNull(message = "La descripción de la tarea es obligatoria")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        @Schema(description = "Detalle de las actividades de la tarea", example = "Reunir los avances del equipo",
                maxLength = 500)
        String description
){}

