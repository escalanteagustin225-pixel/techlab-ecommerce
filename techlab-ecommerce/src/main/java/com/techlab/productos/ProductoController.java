package com.techlab.productos;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Productos. Endpoints bajo /api/productos.
 * Cubre el flujo del enunciado: GET listar, GET por id, POST, PUT, DELETE,
 * mas busqueda, catalogo polimorfico y alerta de stock bajo.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // GET /api/productos        -> lista todos
    // GET /api/productos?nombre=coca -> busca por nombre
    @GetMapping
    public List<Producto> listar(@RequestParam(required = false) String nombre) {
        if (nombre != null && !nombre.isBlank()) {
            return productoService.buscarPorNombre(nombre);
        }
        return productoService.listar();
    }

    // GET /api/productos/{id}   -> detalle individual
    @GetMapping("/{id}")
    public Producto obtener(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    // GET /api/productos/catalogo -> descripciones polimorficas
    @GetMapping("/catalogo")
    public List<String> catalogo() {
        return productoService.catalogoDetallado();
    }

    // GET /api/productos/stock-bajo?umbral=5 -> alerta de stock minimo
    @GetMapping("/stock-bajo")
    public List<Producto> stockBajo(@RequestParam(defaultValue = "5") int umbral) {
        return productoService.stockBajo(umbral);
    }

    // POST /api/productos       -> alta (acepta Producto, Bebida o Comida via campo "tipo")
    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        Producto creado = productoService.crear(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // PUT /api/productos/{id}   -> actualizacion completa
    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return productoService.actualizar(id, producto);
    }

    // PATCH /api/productos/{id}/precio-stock?precio=...&stock=... -> actualizacion parcial
    @PatchMapping("/{id}/precio-stock")
    public Producto actualizarPrecioStock(
            @PathVariable Long id,
            @RequestParam(required = false) String precio,
            @RequestParam(required = false) String stock) {
        return productoService.actualizarPrecioYStock(id, precio, stock);
    }

    // DELETE /api/productos/{id} -> baja
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
