package com.techlab.productos;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Subclase Bebida. HEREDA de Producto y agrega el atributo 'volumenLitros'.
 * Comparte la tabla 'productos' con el valor discriminador "BEBIDA".
 */
@Entity
@DiscriminatorValue("BEBIDA")
public class Bebida extends Producto {

    private Double volumenLitros;

    public Bebida() {
        super();
    }

    public Bebida(String nombre, String descripcion, Double precio, String categoria,
                  String imagen, Integer stock, Double volumenLitros) {
        super(nombre, descripcion, precio, categoria, imagen, stock);
        this.volumenLitros = volumenLitros;
    }

    /** Sobrescritura POLIMORFICA: agrega el volumen. */
    @Override
    public String descripcionDetallada() {
        return "[Bebida] " + getNombre() + " - $" + getPrecio()
                + " - " + volumenLitros + "L (stock: " + getStock() + ")";
    }

    public Double getVolumenLitros() { return volumenLitros; }
    public void setVolumenLitros(Double volumenLitros) { this.volumenLitros = volumenLitros; }
}
