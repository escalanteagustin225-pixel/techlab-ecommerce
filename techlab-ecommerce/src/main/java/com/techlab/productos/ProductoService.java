package com.techlab.productos;

import com.techlab.excepciones.OperacionNoPermitidaException;
import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.pedidos.LineaPedidoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de Productos: concentra la logica de negocio (la "P" de POO
 * colaborando con el repositorio). El controlador solo delega aca.
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final LineaPedidoRepository lineaPedidoRepository;

    public ProductoService(ProductoRepository productoRepository,
                           LineaPedidoRepository lineaPedidoRepository) {
        this.productoRepository = productoRepository;
        this.lineaPedidoRepository = lineaPedidoRepository;
    }

    // Listar todos
    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    // Detalle individual por ID
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
    }

    // Buscar por nombre (parcial)
    public List<Producto> buscarPorNombre(String nombre) {
        return productoRepository.findByNombreContainingIgnoreCase(nombre);
    }

    // Alta de un producto nuevo
    public Producto crear(Producto producto) {
        return productoRepository.save(producto);
    }

    // Guardar cambios de un producto existente (lo usa PedidoService al descontar stock)
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    // Actualizacion completa de un producto existente (PUT)
    public Producto actualizar(Long id, Producto datos) {
        Producto producto = buscarPorId(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setCategoria(datos.getCategoria());
        producto.setImagen(datos.getImagen());
        producto.setStock(datos.getStock());
        return productoRepository.save(producto);
    }

    /**
     * Actualizacion parcial de precio y/o stock con validacion de coherencia.
     * Si el valor llega como texto, se convierte con try/catch demostrando
     * el manejo de NumberFormatException (requisito de la consigna).
     */
    public Producto actualizarPrecioYStock(Long id, String precioTexto, String stockTexto) {
        Producto producto = buscarPorId(id);

        if (precioTexto != null && !precioTexto.isBlank()) {
            try {
                double nuevoPrecio = Double.parseDouble(precioTexto.trim());
                if (nuevoPrecio < 0) {
                    throw new IllegalArgumentException("El precio no puede ser negativo.");
                }
                producto.setPrecio(nuevoPrecio);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El precio '" + precioTexto + "' no es un numero valido.");
            }
        }

        if (stockTexto != null && !stockTexto.isBlank()) {
            try {
                int nuevoStock = Integer.parseInt(stockTexto.trim());
                if (nuevoStock < 0) {
                    throw new IllegalArgumentException("El stock no puede ser negativo.");
                }
                producto.setStock(nuevoStock);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "El stock '" + stockTexto + "' no es un numero entero valido.");
            }
        }

        return productoRepository.save(producto);
    }

    // Baja por ID
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        // No se puede borrar un producto que ya forma parte de un pedido:
        // rompería el historial (integridad referencial).
        if (lineaPedidoRepository.existsByProductoId(id)) {
            throw new OperacionNoPermitidaException(
                    "No se puede eliminar '" + producto.getNombre()
                    + "' porque forma parte de uno o más pedidos. "
                    + "Podés poner su stock en 0 para dejar de venderlo.");
        }
        productoRepository.delete(producto);
    }

    /**
     * Devuelve el catalogo como descripciones detalladas.
     * Demuestra POLIMORFISMO: cada producto responde con su propia version
     * de descripcionDetallada() segun sea Producto, Bebida o Comida.
     */
    public List<String> catalogoDetallado() {
        return productoRepository.findAll()
                .stream()
                .map(Producto::descripcionDetallada)
                .toList();
    }

    // Alerta de stock minimo
    public List<Producto> stockBajo(int umbral) {
        return productoRepository.findByStockLessThanEqual(umbral);
    }
}
