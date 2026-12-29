package com.techlab.pedidos;

import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.pedidos.dto.CrearPedidoDTO;
import com.techlab.pedidos.dto.ItemPedidoDTO;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoService;
import com.techlab.usuarios.Usuario;
import com.techlab.usuarios.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de Pedidos: orquesta la creacion de pedidos validando stock,
 * descontandolo y calculando el total. Colabora con ProductoService y
 * UsuarioService (ejemplo de colaboracion entre clases / POO).
 */
@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoService productoService;
    private final UsuarioService usuarioService;

    public PedidoService(PedidoRepository pedidoRepository,
                         ProductoService productoService,
                         UsuarioService usuarioService) {
        this.pedidoRepository = pedidoRepository;
        this.productoService = productoService;
        this.usuarioService = usuarioService;
    }

    /**
     * Crea un pedido nuevo:
     *  1. Verifica el usuario.
     *  2. Por cada item valida que haya stock suficiente (sino lanza
     *     StockInsuficienteException -> HTTP 400).
     *  3. Crea las lineas, descuenta el stock y calcula el total.
     *  4. Guarda el pedido en estado PENDIENTE.
     *
     * @Transactional: si algo falla a mitad de camino, se revierte todo
     * (no queda stock descontado de un pedido que nunca se creo).
     */
    @Transactional
    public Pedido crearPedido(CrearPedidoDTO dto) {
        Usuario usuario = usuarioService.buscarPorId(dto.getUsuarioId());

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);

        for (ItemPedidoDTO item : dto.getItems()) {
            Producto producto = productoService.buscarPorId(item.getProductoId());
            int cantidad = item.getCantidad();

            // Validacion de stock
            if (!producto.hayStockSuficiente(cantidad)) {
                throw new StockInsuficienteException(
                        producto.getNombre(), cantidad, producto.getStock());
            }

            // Descontar stock y crear la linea
            producto.descontarStock(cantidad);
            productoService.guardar(producto);

            LineaPedido linea = new LineaPedido(producto, cantidad);
            pedido.agregarLinea(linea);
        }

        pedido.calcularTotal();
        return pedidoRepository.save(pedido);
    }

    public List<Pedido> listar() {
        return pedidoRepository.findAll();
    }

    public Pedido buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido", id));
    }

    public List<Pedido> historialDeUsuario(Long usuarioId) {
        // Verifica que el usuario exista para devolver 404 si no
        usuarioService.buscarPorId(usuarioId);
        return pedidoRepository.findByUsuarioId(usuarioId);
    }

    /**
     * Cambia el estado del pedido (pendiente, confirmado, enviado, etc.).
     */
    public Pedido cambiarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarPorId(id);
        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }
}
