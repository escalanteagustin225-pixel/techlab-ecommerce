/* =========================================================
   api.js — capa de acceso a la API REST de TechLab
   Cambiá BASE si tu backend corre en otra URL/puerto.
   ========================================================= */

// Con Live Server (otro puerto) la API está en localhost:8080.
// Publicada, la tienda y la API comparten dirección y alcanza con "/api".
const EN_LOCAL = ["localhost", "127.0.0.1"].includes(location.hostname);
const API_BASE = EN_LOCAL && location.port !== "8080" ? "http://localhost:8080/api" : "/api";

/**
 * Llama a la API y devuelve el JSON.
 * Si la respuesta es un error (4xx/5xx), lanza un Error con el mensaje
 * que manda el backend (ErrorResponse.message), para mostrarlo al usuario.
 */
async function request(path, options = {}) {
  const res = await fetch(API_BASE + path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });

  // 204 No Content (por ejemplo, un DELETE) no trae cuerpo
  if (res.status === 204) return null;

  let data = null;
  const text = await res.text();
  if (text) {
    try { data = JSON.parse(text); } catch { data = text; }
  }

  if (!res.ok) {
    const msg = (data && data.message) ? data.message
              : (typeof data === "string" && data) ? data
              : `Error ${res.status}`;
    throw new Error(msg);
  }
  return data;
}

const api = {
  // ---- Productos ----
  listarProductos: (nombre) =>
    request("/productos" + (nombre ? `?nombre=${encodeURIComponent(nombre)}` : "")),
  obtenerProducto: (id) => request(`/productos/${id}`),
  crearProducto: (producto) =>
    request("/productos", { method: "POST", body: JSON.stringify(producto) }),
  actualizarProducto: (id, producto) =>
    request(`/productos/${id}`, { method: "PUT", body: JSON.stringify(producto) }),
  eliminarProducto: (id) =>
    request(`/productos/${id}`, { method: "DELETE" }),
  stockBajo: (umbral) => request(`/productos/stock-bajo?umbral=${umbral}`),

  // ---- Categorías ----
  listarCategorias: () => request("/categorias"),
  crearCategoria: (cat) =>
    request("/categorias", { method: "POST", body: JSON.stringify(cat) }),
  eliminarCategoria: (id) =>
    request(`/categorias/${id}`, { method: "DELETE" }),

  // ---- Usuarios ----
  listarUsuarios: () => request("/usuarios"),
  crearUsuario: (usuario) =>
    request("/usuarios", { method: "POST", body: JSON.stringify(usuario) }),

  // ---- Pedidos ----
  crearPedido: (pedido) =>
    request("/pedidos", { method: "POST", body: JSON.stringify(pedido) }),
  listarPedidos: () => request("/pedidos"),
  historialUsuario: (usuarioId) => request(`/usuarios/${usuarioId}/pedidos`),
  cambiarEstado: (pedidoId, estado) =>
    request(`/pedidos/${pedidoId}/estado`, { method: "PATCH", body: JSON.stringify({ estado }) }),
};
