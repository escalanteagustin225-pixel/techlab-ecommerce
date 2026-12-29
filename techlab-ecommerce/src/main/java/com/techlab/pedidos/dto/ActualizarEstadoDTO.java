package com.techlab.pedidos.dto;

import com.techlab.pedidos.EstadoPedido;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo para cambiar el estado de un pedido (PATCH /api/pedidos/{id}/estado).
 */
public class ActualizarEstadoDTO {

    @NotNull(message = "El estado es obligatorio")
    private EstadoPedido estado;

    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
}
