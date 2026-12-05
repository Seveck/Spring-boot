package com.taskflow.api.controllers;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.services.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/category")
@Tag(name = "Categorías", description = "Gestión de las categorías en TaskFlow")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService){
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Devuelve todas las categorías registradas.")
    @ApiResponse(responseCode = "200", description = "Lista de categorías, vacía si todavía no hay categorías")
    public ResponseEntity<List<CategoryResponseDTO>> findAll(){
        return ResponseEntity.status(HttpStatus.OK).body(categoryService.getAllCategorys());
    }

    @PostMapping
    @Operation(summary = "Crear una categoría", description = "Registra una categoría con un nombre único y devuelve sus datos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Categoría creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Cuerpo de la solicitud ausente o inválido"),
            @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
    })
    public ResponseEntity<CategoryResponseDTO> save(@Valid @RequestBody CategoryRequestDTO requestDTO){
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(requestDTO));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Actualizar una categoría", description = "Reemplaza el nombre y la descripción de la categoría indicada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
            @ApiResponse(responseCode = "400", description = "ID inválido o datos de la solicitud inválidos",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 400,
                                      "error": "Error de Validación",
                                      "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                      "path": "/api/v1/category/4",
                                      "timestamp": "2026-12-02T20:00:00",
                                      "validationErrors": {
                                        "name": "El nombre de la categoría no puede estar vacío"
                                      }
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "No existe una categoría con el ID indicado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 404,
                                      "error": "Recurso No Encontrado",
                                      "message": "No se encontró la categoría con ID 999",
                                      "path": "/api/v1/category/999",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "409", description = "Otra categoría ya usa ese nombre.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 409,
                                      "error": "Conflicto de Recurso",
                                      "message": "Ya existe una categoría con ese nombre",
                                      "path": "/api/v1/category/4",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "415", description = "El tipo de contenido no es compatible.",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 415,
                                      "error": "Tipo de Contenido No Compatible",
                                      "message": "Envía el cuerpo de la solicitud como application/json.",
                                      "path": "/api/v1/category/4",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """))),
            @ApiResponse(responseCode = "500", description = "Error Interno del Servidor",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "status": 500,
                                      "error": "Error Interno del Servidor",
                                      "message": "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.",
                                      "path": "/api/v1/category/4",
                                      "timestamp": "2026-12-02T20:00:00"
                                    }
                                    """)))
    })
    public ResponseEntity<CategoryResponseDTO> updateCategory(
            @Parameter(description = "Identificador de la categoría", example = "4") @PathVariable Long id,
            @Valid @RequestBody CategoryRequestDTO requestDTO) {
        return ResponseEntity.ok(categoryService.updateCategory(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una categoría", description = "Elimina la categoría identificada por su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
            @ApiResponse(responseCode = "400", description = "El ID debe ser un número entero"),
            @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id){
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
