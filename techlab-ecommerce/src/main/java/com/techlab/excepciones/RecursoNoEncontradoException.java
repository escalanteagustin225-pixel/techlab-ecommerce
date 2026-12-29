package com.techlab.excepciones;

/**
 * Excepcion personalizada para cuando no se encuentra un recurso
 * (producto, pedido, usuario, categoria) por su ID.
 * El GlobalExceptionHandler la traduce a un HTTP 404 Not Found.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con ID " + id + " no encontrado.");
    }
}
