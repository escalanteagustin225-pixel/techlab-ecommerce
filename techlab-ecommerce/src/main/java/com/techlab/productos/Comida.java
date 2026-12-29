package com.techlab.productos;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

/**
 * Subclase Comida. HEREDA de Producto y agrega 'fechaVencimiento'.
 * Comparte la tabla 'productos' con el valor discriminador "COMIDA".
 */
@Entity
@DiscriminatorValue("COMIDA")
public class Comida extends Producto {

    private LocalDate fechaVencimiento;

    public Comida() {
        super();
    }

    public Comida(String nombre, String descripcion, Double precio, String categoria,
                  String imagen, Integer stock, LocalDate fechaVencimiento) {
        super(nombre, descripcion, precio, categoria, imagen, stock);
        this.fechaVencimiento = fechaVencimiento;
    }

    /** Sobrescritura POLIMORFICA: agrega la fecha de vencimiento. */
    @Override
    public String descripcionDetallada() {
        return "[Comida] " + getNombre() + " - $" + getPrecio()
                + " - vence: " + fechaVencimiento + " (stock: " + getStock() + ")";
    }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }
}
