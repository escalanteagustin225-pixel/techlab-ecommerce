package com.techlab.pedidos;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.techlab.productos.Producto;
import jakarta.persistence.*;

/**
 * LineaPedido: objeto intermedio que asocia un Producto con la cantidad
 * pedida dentro de un Pedido, y guarda el subtotal (precio * cantidad).
 * Relacion: muchas lineas pertenecen a un Pedido (ManyToOne) y cada linea
 * referencia un Producto (ManyToOne).
 */
@Entity
@Table(name = "lineas_pedido")
public class LineaPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "producto_id")
    private Producto producto;

    private int cantidad;

    private double precioUnitario;

    private double subtotal;

    // Lado "propietario inverso" de la relacion con Pedido.
    // @JsonIgnore evita recursividad infinita al serializar.
    @ManyToOne
    @JoinColumn(name = "pedido_id")
    @JsonIgnore
    private Pedido pedido;

    public LineaPedido() {
    }

    public LineaPedido(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
        this.subtotal = this.precioUnitario * cantidad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
}
