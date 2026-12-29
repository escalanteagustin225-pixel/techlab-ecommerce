package com.techlab.excepciones;

/**
 * Excepcion personalizada que se lanza cuando se intenta crear un pedido
 * con una cantidad mayor al stock disponible del producto.
 * El GlobalExceptionHandler la traduce a un HTTP 400 Bad Request.
 */
public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }

    public StockInsuficienteException(String nombreProducto, int solicitado, int disponible) {
        super("Stock insuficiente para '" + nombreProducto + "'. Solicitado: "
                + solicitado + ", disponible: " + disponible + ".");
    }
}
