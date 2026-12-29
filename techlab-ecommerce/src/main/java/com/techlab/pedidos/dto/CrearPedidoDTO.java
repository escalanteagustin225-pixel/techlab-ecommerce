package com.techlab.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Cuerpo de la peticion POST /api/pedidos.
 * Trae el usuario que compra y la lista de items (producto + cantidad).
 */
public class CrearPedidoDTO {

    @NotNull(message = "El usuarioId es obligatorio")
    private Long usuarioId;

    @NotEmpty(message = "El pedido debe tener al menos un item")
    @Valid
    private List<ItemPedidoDTO> items;

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public List<ItemPedidoDTO> getItems() { return items; }
    public void setItems(List<ItemPedidoDTO> items) { this.items = items; }
}
