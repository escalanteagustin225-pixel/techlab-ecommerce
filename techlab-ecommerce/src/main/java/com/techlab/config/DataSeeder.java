package com.techlab.config;

import com.techlab.categorias.Categoria;
import com.techlab.categorias.CategoriaRepository;
import com.techlab.productos.Bebida;
import com.techlab.productos.Comida;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoRepository;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Carga datos de ejemplo al iniciar la aplicacion (solo si la base esta vacia),
 * asi los endpoints GET devuelven informacion desde el primer arranque.
 * Incluye un Producto generico, una Bebida y una Comida para mostrar herencia.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public DataSeeder(ProductoRepository productoRepository,
                      CategoriaRepository categoriaRepository,
                      UsuarioRepository usuarioRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        if (productoRepository.count() > 0) {
            return; // ya hay datos, no duplicar
        }

        // Categorias
        categoriaRepository.save(new Categoria("Bebidas", "Gaseosas, aguas y jugos"));
        categoriaRepository.save(new Categoria("Almacen", "Productos de almacen y secos"));
        categoriaRepository.save(new Categoria("Tecnologia", "Accesorios y electronica"));

        // Producto generico
        productoRepository.save(new Producto(
                "Auriculares Bluetooth", "Auriculares inalambricos con estuche de carga",
                25000.0, "Tecnologia", "https://picsum.photos/seed/auriculares/300", 15));

        // Bebida (subclase)
        productoRepository.save(new Bebida(
                "Coca-Cola 1.5L", "Gaseosa cola botella 1.5 litros",
                1800.0, "Bebidas", "https://picsum.photos/seed/coca/300", 40, 1.5));

        // Comida (subclase)
        productoRepository.save(new Comida(
                "Alfajores x6", "Caja de 6 alfajores de dulce de leche",
                3500.0, "Almacen", "https://picsum.photos/seed/alfajor/300", 8,
                LocalDate.now().plusMonths(3)));

        // Usuario de ejemplo
        usuarioRepository.save(new Usuario("Cliente de ejemplo", "cliente@example.com"));

        System.out.println(">> Datos de ejemplo cargados (3 categorias, 3 productos, 1 usuario).");
    }
}
