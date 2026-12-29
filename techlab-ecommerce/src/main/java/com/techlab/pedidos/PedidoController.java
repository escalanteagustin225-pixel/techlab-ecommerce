package com.techlab.pedidos;

import com.techlab.pedidos.dto.ActualizarEstadoDTO;
import com.techlab.pedidos.dto.CrearPedidoDTO;
import com.techlab.pedidos.dto.PedidoResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de Pedidos.
 * Base /api. Incluye el historial por usuario en /api/usuarios/{id}/pedidos
 * tal como pide el flujo del enunciado.
 */
@RestController
@RequestMapping("/api")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // POST /api/pedidos -> crea un pedido (valida stock, descuenta y calcula total)
    @PostMapping("/pedidos")
    public ResponseEntity<PedidoResponseDTO> crear(@Valid @RequestBody CrearPedidoDTO dto) {
        Pedido pedido = pedidoService.crearPedido(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(new PedidoResponseDTO(pedido));
    }

    // GET /api/pedidos -> lista todos los pedidos
    @GetMapping("/pedidos")
    public List<PedidoResponseDTO> listar() {
        return pedidoService.listar().stream()
                .map(PedidoResponseDTO::new)
                .toList();
    }

    // GET /api/pedidos/{id} -> detalle de un pedido
    @GetMapping("/pedidos/{id}")
    public PedidoResponseDTO obtener(@PathVariable Long id) {
        return new PedidoResponseDTO(pedidoService.buscarPorId(id));
    }

    // PATCH /api/pedidos/{id}/estado -> cambia el estado del pedido
    @PatchMapping("/pedidos/{id}/estado")
    public PedidoResponseDTO cambiarEstado(@PathVariable Long id,
                                           @Valid @RequestBody ActualizarEstadoDTO dto) {
        return new PedidoResponseDTO(pedidoService.cambiarEstado(id, dto.getEstado()));
    }

    // GET /api/usuarios/{usuarioId}/pedidos -> historial de pedidos del usuario
    @GetMapping("/usuarios/{usuarioId}/pedidos")
    public List<PedidoResponseDTO> historialUsuario(@PathVariable Long usuarioId) {
        return pedidoService.historialDeUsuario(usuarioId).stream()
                .map(PedidoResponseDTO::new)
                .toList();
    }
}
