package com.taskflow.api.dto;

import com.taskflow.api.model.Task;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Datos de una tarea devueltos por la API")
public record TaskResponseDTO(
        @Schema(description = "Identificador de la tarea", example = "12")
        Long id,
        @Schema(description = "Título de la tarea", example = "Preparar informe semanal")
        String title,
        @Schema(description = "Detalle de las actividades de la tarea", example = "Reunir los avances del equipo")
        String description,
        @Schema(description = "Indica si la tarea está completada", example = "false")
        boolean completed,
        @Schema(description = "Fecha y hora local de creación de la tarea", example = "2026-12-01T09:30:00")
        LocalDateTime createdAt
) {
    public static TaskResponseDTO fromEntity(Task task){
        return  new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDesciption(),
                task.isCompleted(),
                task.getCreatedAt()
        );
    }
    public static Task fromModel(TaskResponseDTO responseDTO){
        return  new Task(
                responseDTO.id(),
                responseDTO.title(),
                responseDTO.completed(),
                responseDTO.description(),
                responseDTO.createdAt()
        );
    }

}
