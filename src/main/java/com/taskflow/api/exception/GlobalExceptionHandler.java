package com.taskflow.api.exception;

import com.taskflow.api.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final String INTERNAL_ERROR = "Error Interno del Servidor";
    private static final String INTERNAL_MESSAGE =
            "Ocurrió un error inesperado en el sistema. Por favor contacte al administrador.";

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, "Recurso No Encontrado", ex.getMessage(), request);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponseDTO> handleDuplicateResource(
            DuplicateResourceException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.CONFLICT, "Conflicto de Recurso", ex.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDTO> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {
        return errorResponse(HttpStatus.UNAUTHORIZED, "No Autorizado", "Usuario o contraseña incorrectos.", request);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            if ("NotBlank".equals(fieldError.getCode())) {
                errors.put(fieldError.getField(), fieldError.getDefaultMessage());
            } else {
                errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
            }
        }

        ErrorResponseDTO body = new ErrorResponseDTO(
                status.value(), "Error de Validación",
                "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                requestPath(request), LocalDateTime.now(), errors);
        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(
            Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (body instanceof ErrorResponseDTO) {
            return super.createResponseEntity(body, headers, status, request);
        }

        HttpStatus knownStatus = HttpStatus.resolve(status.value());
        String error = knownStatus != null ? knownStatus.getReasonPhrase() : "Error HTTP";
        String message = body instanceof ProblemDetail problem ? problem.getDetail() : error;
        if (status.is5xxServerError()) {
            error = INTERNAL_ERROR;
            message = INTERNAL_MESSAGE;
        } else if (status.equals(HttpStatus.UNSUPPORTED_MEDIA_TYPE)) {
            error = "Tipo de Contenido No Compatible";
            message = "Envía el cuerpo de la solicitud como application/json.";
        }
        ErrorResponseDTO response = new ErrorResponseDTO(status.value(), error, message, requestPath(request));
        return super.createResponseEntity(response, headers, status, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedException(Exception ex, HttpServletRequest request) {
        logger.error("Error inesperado al procesar " + request.getRequestURI(), ex);
        return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR, INTERNAL_MESSAGE, request);
    }

    private ResponseEntity<ErrorResponseDTO> errorResponse(
            HttpStatus status, String error, String message, HttpServletRequest request) {
        ErrorResponseDTO body = new ErrorResponseDTO(status.value(), error, message, request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }

    private String requestPath(WebRequest request) {
        return ((ServletWebRequest) request).getRequest().getRequestURI();
    }
}
