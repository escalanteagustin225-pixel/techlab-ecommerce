package com.techlab.excepciones;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Estructura uniforme para las respuestas de error de la API.
 * Asi el frontend siempre recibe el mismo formato JSON ante un error.
 */
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validaciones; // errores campo por campo (puede ser null)

    public ErrorResponse(int status, String error, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public ErrorResponse(int status, String error, String message, String path,
                         Map<String, String> validaciones) {
        this(status, error, message, path);
        this.validaciones = validaciones;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public String getMessage() { return message; }
    public String getPath() { return path; }
    public Map<String, String> getValidaciones() { return validaciones; }
}
