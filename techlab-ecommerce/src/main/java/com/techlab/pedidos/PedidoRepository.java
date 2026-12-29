package com.techlab.pedidos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Historial de pedidos de un usuario (para GET /api/usuarios/{id}/pedidos)
    List<Pedido> findByUsuarioId(Long usuarioId);
}
