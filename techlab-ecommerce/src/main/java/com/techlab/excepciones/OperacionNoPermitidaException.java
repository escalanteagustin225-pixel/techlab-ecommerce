package com.techlab.excepciones;

/**
 * Se lanza cuando una operacion no se puede realizar por reglas de negocio,
 * por ejemplo, eliminar un producto que ya forma parte de un pedido.
 * El GlobalExceptionHandler la traduce a un HTTP 409 Conflict.
 */
public class OperacionNoPermitidaException extends RuntimeException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
