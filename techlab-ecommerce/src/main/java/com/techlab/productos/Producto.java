package com.techlab.productos;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Entidad Producto (clase BASE de la jerarquia).
 *
 * HERENCIA (JPA): se usa estrategia SINGLE_TABLE. Producto, Bebida y Comida
 * conviven en la tabla 'productos', diferenciadas por la columna discriminadora
 * 'tipo_producto'.
 *
 * POLIMORFISMO (JSON): @JsonTypeInfo + @JsonSubTypes permiten que al enviar/recibir
 * JSON con el campo "tipo" Jackson sepa si crear un Producto, una Bebida o una Comida.
 * Si no se envia "tipo", se crea un Producto generico (defaultImpl).
 */
@Entity
@Table(name = "productos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_producto", discriminatorType = DiscriminatorType.STRING)
@DiscriminatorValue("GENERICO")
@JsonTypeName("GENERICO")
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "tipo",
        defaultImpl = Producto.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Bebida.class, name = "BEBIDA"),
        @JsonSubTypes.Type(value = Comida.class, name = "COMIDA")
})
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @PositiveOrZero(message = "El precio no puede ser negativo")
    private Double precio;

    private String categoria;

    @Column(name = "imagen_url")
    private String imagen;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stock;

    public Producto() {
    }

    public Producto(String nombre, String descripcion, Double precio,
                    String categoria, String imagen, Integer stock) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.categoria = categoria;
        this.imagen = imagen;
        this.stock = stock;
    }

    /**
     * Metodo POLIMORFICO. La clase base da una descripcion generica;
     * Bebida y Comida lo sobrescriben para agregar sus datos propios.
     */
    public String descripcionDetallada() {
        return "[Producto] " + nombre + " - $" + precio + " (stock: " + stock + ")";
    }

    // ---- Logica de dominio reutilizable ----

    public boolean hayStockSuficiente(int cantidad) {
        return this.stock != null && this.stock >= cantidad;
    }

    public void descontarStock(int cantidad) {
        if (!hayStockSuficiente(cantidad)) {
            throw new IllegalArgumentException(
                    "No se puede descontar " + cantidad + " unidades de '" + nombre + "'.");
        }
        this.stock -= cantidad;
    }

    // ---- Getters y Setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
}
