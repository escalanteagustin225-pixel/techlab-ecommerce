package com.techlab.pedidos;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Long> {

    // Permite saber si un producto ya forma parte de algun pedido
    boolean existsByProductoId(Long productoId);
}
