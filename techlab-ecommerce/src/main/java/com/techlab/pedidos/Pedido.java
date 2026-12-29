package com.techlab.pedidos;

import com.techlab.usuarios.Usuario;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Pedido (u Orden). Contiene la lista de lineas (productos + cantidades),
 * el total calculado, el estado y el usuario que lo realizo.
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    private EstadoPedido estado;

    private double total;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    // Un pedido tiene muchas lineas. cascade=ALL guarda/borra las lineas junto al pedido.
    // fetch EAGER: trae las lineas junto con el pedido para poder mapearlas a DTO
    // fuera de la transaccion sin LazyInitializationException.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.EAGER)
    private List<LineaPedido> lineas = new ArrayList<>();

    public Pedido() {
        this.fecha = LocalDateTime.now();
        this.estado = EstadoPedido.PENDIENTE;
    }

    /** Agrega una linea al pedido manteniendo la relacion en ambos sentidos. */
    public void agregarLinea(LineaPedido linea) {
        linea.setPedido(this);
        this.lineas.add(linea);
    }

    /** Recalcula el total sumando los subtotales de cada linea. */
    public void calcularTotal() {
        double suma = 0;
        for (LineaPedido linea : lineas) {
            suma += linea.getSubtotal();
        }
        this.total = suma;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public List<LineaPedido> getLineas() { return lineas; }
    public void setLineas(List<LineaPedido> lineas) { this.lineas = lineas; }
}
