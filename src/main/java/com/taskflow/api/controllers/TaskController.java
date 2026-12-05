package com.taskflow.api.controllers;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.services.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/task", "/api/v1/tasks"})
@Tag(name = "Tareas", description = "Gestión del ciclo de vida de las tareas en TaskFlow")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService){
        this.taskService = taskService;
    }

    @PostMapping
    @Operation(summary = "Crear nueva tarea", description = "Registra una tarea pendiente y devuelve los datos de la tarea creada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tarea creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Cuerpo de la solicitud ausente o inválido"),
            @ApiResponse(responseCode = "500", description = "Error al crear la tarea, por ejemplo, si se alcanzó el límite de tareas")
    })
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO requestDTO){
        TaskResponseDTO createdTask = taskService.createTask(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTask.id())
                .toUri();
        return ResponseEntity.created(location).body(createdTask);
    }

    @GetMapping
    @Operation(summary = "Listar tareas",
            description = "Devuelve las tareas. Cuando se envían ambos filtros, tiene prioridad el estado de completado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de tareas, vacía si no hay coincidencias"),
            @ApiResponse(responseCode = "400", description = "Valor inválido para el filtro de estado")
    })
    public ResponseEntity<Map<String, Object>> getAllTasks(
            @Parameter(description = "Filtra por tareas completadas (true) o pendientes (false)", example = "false")
            @RequestParam(required = false) Boolean completed,
            @Parameter(description = "Busca una parte del título sin distinguir mayúsculas y minúsculas", example = "informe")
            @RequestParam(required = false) String search){
        List<TaskResponseDTO> tasks = taskService.getAllTasks(completed, search);
        String message = tasks.isEmpty()
                ? "Acceso autorizado. No hay tareas registradas."
                : "Tareas obtenidas correctamente.";
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", message);
        response.put("tasks", tasks);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una tarea", description = "Devuelve los datos de la tarea identificada por su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea encontrada"),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero"),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable Long id){
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar una tarea", description = "Reemplaza el título y la descripción de la tarea indicada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea actualizada"),
            @ApiResponse(responseCode = "400", description = "ID inválido o cuerpo de la solicitud ausente o inválido"),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO requestDTO){
        return ResponseEntity.ok(taskService.updateTask(id, requestDTO));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Marcar una tarea como completada", description = "Establece el estado de completado y devuelve la tarea.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tarea marcada como completada"),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero"),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<TaskResponseDTO> markAsCompleted(@PathVariable Long id){
        return ResponseEntity.ok(taskService.markAsCompleted(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarea", description = "Elimina la tarea identificada por su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tarea eliminada"),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero"),
            @ApiResponse(responseCode = "404", description = "Tarea no encontrada")
    })
    public ResponseEntity<Void> deleteTask(@PathVariable Long id){
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
