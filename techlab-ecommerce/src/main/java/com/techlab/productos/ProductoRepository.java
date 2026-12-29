package com.techlab.productos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio de Producto. Spring Data genera la implementacion automaticamente.
 * Los metodos "findBy..." se traducen solos a consultas SQL.
 */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Busqueda por nombre (parcial, sin distinguir mayusculas/minusculas)
    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    // Productos con stock por debajo de un umbral (para alertas de stock minimo)
    List<Producto> findByStockLessThanEqual(Integer umbral);

    // Productos por categoria
    List<Producto> findByCategoriaIgnoreCase(String categoria);
}
