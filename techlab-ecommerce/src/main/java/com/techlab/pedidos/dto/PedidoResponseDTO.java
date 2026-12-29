package com.techlab.pedidos.dto;

import com.techlab.pedidos.LineaPedido;
import com.techlab.pedidos.Pedido;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de respuesta de un Pedido. Se usa para devolver una vista limpia
 * al frontend (sin exponer las entidades ni provocar recursividad).
 */
public class PedidoResponseDTO {

    private Long id;
    private LocalDateTime fecha;
    private String estado;
    private double total;
    private Long usuarioId;
    private String usuarioNombre;
    private List<LineaResponseDTO> lineas;

    public PedidoResponseDTO(Pedido pedido) {
        this.id = pedido.getId();
        this.fecha = pedido.getFecha();
        this.estado = pedido.getEstado().name();
        this.total = pedido.getTotal();
        if (pedido.getUsuario() != null) {
            this.usuarioId = pedido.getUsuario().getId();
            this.usuarioNombre = pedido.getUsuario().getNombre();
        }
        this.lineas = pedido.getLineas().stream()
                .map(LineaResponseDTO::new)
                .toList();
    }

    public Long getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public double getTotal() { return total; }
    public Long getUsuarioId() { return usuarioId; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public List<LineaResponseDTO> getLineas() { return lineas; }

    /**
     * DTO anidado para cada linea del pedido.
     */
    public static class LineaResponseDTO {
        private Long productoId;
        private String productoNombre;
        private int cantidad;
        private double precioUnitario;
        private double subtotal;

        public LineaResponseDTO(LineaPedido linea) {
            this.productoId = linea.getProducto().getId();
            this.productoNombre = linea.getProducto().getNombre();
            this.cantidad = linea.getCantidad();
            this.precioUnitario = linea.getPrecioUnitario();
            this.subtotal = linea.getSubtotal();
        }

        public Long getProductoId() { return productoId; }
        public String getProductoNombre() { return productoNombre; }
        public int getCantidad() { return cantidad; }
        public double getPrecioUnitario() { return precioUnitario; }
        public double getSubtotal() { return subtotal; }
    }
}
