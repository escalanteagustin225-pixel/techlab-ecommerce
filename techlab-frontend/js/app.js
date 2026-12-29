/* =========================================================
   app.js — lógica del frontend TechLab Almacén
   ========================================================= */

// ---------- Estado ----------
const state = {
  productos: [],
  categorias: [],
  usuarios: [],
  filtroCategoria: null,
  busqueda: "",
  carrito: new Map(),   // productoId -> { producto, cantidad }
};

// ---------- Helpers ----------
const $  = (sel, ctx = document) => ctx.querySelector(sel);
const $$ = (sel, ctx = document) => [...ctx.querySelectorAll(sel)];

// Escapa texto cargado por usuarios antes de insertarlo como HTML (evita XSS)
const esc = (t) => String(t ?? "").replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);

const money = (n) =>
  "$" + new Intl.NumberFormat("es-AR", { maximumFractionDigits: 2 }).format(n ?? 0);

const fecha = (iso) => {
  if (!iso) return "";
  const d = new Date(iso);
  return d.toLocaleDateString("es-AR", { day: "2-digit", month: "short", year: "numeric" })
       + " · " + d.toLocaleTimeString("es-AR", { hour: "2-digit", minute: "2-digit" });
};

function toast(msg, tipo = "") {
  const el = document.createElement("div");
  el.className = "toast" + (tipo ? ` toast--${tipo}` : "");
  el.textContent = msg;
  $("#toasts").appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

function debounce(fn, ms = 300) {
  let t;
  return (...a) => { clearTimeout(t); t = setTimeout(() => fn(...a), ms); };
}

// =========================================================
//  RUTEO DE VISTAS
// =========================================================
function mostrarVista(nombre) {
  $$(".view").forEach(v => (v.hidden = true));
  $(`#view-${nombre}`).hidden = false;
  $$(".nav__link").forEach(b => b.classList.toggle("is-active", b.dataset.view === nombre));

  if (nombre === "pedidos") cargarHistorial();
  if (nombre === "admin")  renderTablaProductos();
}

$$("[data-view]").forEach(b =>
  b.addEventListener("click", (e) => { e.preventDefault(); mostrarVista(b.dataset.view); })
);

// =========================================================
//  TIENDA
// =========================================================
async function cargarProductos() {
  try {
    state.productos = await api.listarProductos(state.busqueda);
    renderChips();
    renderGrid();
  } catch (err) {
    mostrarErrorConexion(err);
  }
}

function renderChips() {
  const cats = [...new Set(state.productos.map(p => p.categoria).filter(Boolean))].sort();
  const cont = $("#categoryChips");
  cont.innerHTML = "";
  const todas = chip("Todas", state.filtroCategoria === null, () => { state.filtroCategoria = null; renderChips(); renderGrid(); });
  cont.appendChild(todas);
  cats.forEach(c => {
    cont.appendChild(chip(c, state.filtroCategoria === c, () => {
      state.filtroCategoria = c; renderChips(); renderGrid();
    }));
  });
}
function chip(texto, activo, onClick) {
  const b = document.createElement("button");
  b.className = "chip" + (activo ? " is-active" : "");
  b.textContent = texto;
  b.addEventListener("click", onClick);
  return b;
}

function renderGrid() {
  const grid = $("#productGrid");
  const lista = state.productos.filter(p =>
    !state.filtroCategoria || p.categoria === state.filtroCategoria
  );
  grid.innerHTML = "";
  $("#productEmpty").hidden = lista.length > 0;

  lista.forEach(p => {
    const enCarrito = state.carrito.get(p.id)?.cantidad ?? 0;
    const disponible = (p.stock ?? 0) - enCarrito;
    const stockClass = p.stock === 0 ? "is-zero" : p.stock <= 5 ? "is-low" : "";

    const card = document.createElement("article");
    card.className = "card";
    card.innerHTML = `
      <div class="card__media">
        ${p.imagen ? `<img src="${esc(p.imagen)}" alt="${esc(p.nombre)}" loading="lazy"
              onerror="this.replaceWith(Object.assign(document.createElement('span'),{textContent:'🧺'}))">`
                   : `<span>🧺</span>`}
      </div>
      <div class="card__body">
        ${p.categoria ? `<span class="card__cat">${esc(p.categoria)}</span>` : ""}
        <h3 class="card__name">${esc(p.nombre)}</h3>
        <div class="card__meta">
          <span class="card__price">${money(p.precio)}</span>
          <span class="card__stock ${stockClass}">
            ${p.stock === 0 ? "Sin stock" : `Stock: ${p.stock}`}
          </span>
        </div>
        <button class="card__add" ${disponible <= 0 ? "disabled" : ""}>
          ${disponible <= 0 ? (p.stock === 0 ? "Sin stock" : "Máximo en carrito") : "Agregar"}
        </button>
      </div>`;
    card.querySelector(".card__add").addEventListener("click", () => agregarAlCarrito(p));
    grid.appendChild(card);
  });
}

// búsqueda con debounce
$("#searchInput").addEventListener("input", debounce((e) => {
  state.busqueda = e.target.value.trim();
  cargarProductos();
}, 350));

// =========================================================
//  CARRITO
// =========================================================
function agregarAlCarrito(producto) {
  const item = state.carrito.get(producto.id);
  const actual = item?.cantidad ?? 0;
  if (actual >= producto.stock) {
    toast("No hay más stock disponible", "error");
    return;
  }
  state.carrito.set(producto.id, { producto, cantidad: actual + 1 });
  toast(`${producto.nombre} agregado`, "ok");
  renderCarrito();
  renderGrid();
}

function cambiarCantidad(id, delta) {
  const item = state.carrito.get(id);
  if (!item) return;
  const nueva = item.cantidad + delta;
  if (nueva <= 0) { state.carrito.delete(id); }
  else if (nueva > item.producto.stock) { toast("Llegaste al stock máximo", "error"); return; }
  else { item.cantidad = nueva; }
  renderCarrito();
  renderGrid();
}

function quitarDelCarrito(id) {
  state.carrito.delete(id);
  renderCarrito();
  renderGrid();
}

function totalCarrito() {
  let t = 0;
  state.carrito.forEach(({ producto, cantidad }) => t += producto.precio * cantidad);
  return t;
}

function renderCarrito() {
  const cont = $("#cartItems");
  const vacio = state.carrito.size === 0;
  $("#cartEmpty").hidden = !vacio;
  cont.hidden = vacio;
  $("#checkoutBtn").disabled = vacio;

  const totalUnidades = [...state.carrito.values()].reduce((a, i) => a + i.cantidad, 0);
  $("#cartCount").textContent = totalUnidades;
  $("#cartTotal").textContent = money(totalCarrito());

  cont.innerHTML = "";
  state.carrito.forEach(({ producto, cantidad }) => {
    const linea = document.createElement("div");
    linea.className = "ticket-line";
    linea.innerHTML = `
      <div>
        <div class="ticket-line__name">${esc(producto.nombre)}</div>
        <div class="ticket-line__unit">${money(producto.precio)} c/u</div>
      </div>
      <div class="ticket-line__sub">${money(producto.precio * cantidad)}</div>
      <div class="stepper">
        <button data-act="menos" aria-label="Restar">−</button>
        <span>${cantidad}</span>
        <button data-act="mas" aria-label="Sumar">+</button>
      </div>
      <button class="btn btn--ghost btn--sm ticket-line__rm" data-act="rm">Quitar</button>`;
    linea.querySelector('[data-act="menos"]').addEventListener("click", () => cambiarCantidad(producto.id, -1));
    linea.querySelector('[data-act="mas"]').addEventListener("click", () => cambiarCantidad(producto.id, +1));
    linea.querySelector('[data-act="rm"]').addEventListener("click", () => quitarDelCarrito(producto.id));
    cont.appendChild(linea);
  });
}

// abrir / cerrar drawer
function abrirCarrito() {
  $("#cartDrawer").classList.add("is-open");
  $("#drawerOverlay").hidden = false;
}
function cerrarCarrito() {
  $("#cartDrawer").classList.remove("is-open");
  $("#drawerOverlay").hidden = true;
}
$("#cartToggle").addEventListener("click", abrirCarrito);
$("#cartClose").addEventListener("click", cerrarCarrito);
$("#drawerOverlay").addEventListener("click", cerrarCarrito);

// checkout
$("#checkoutBtn").addEventListener("click", async () => {
  const usuarioId = $("#checkoutUsuario").value;
  if (!usuarioId) { toast("Elegí un cliente", "error"); return; }
  if (usuarioId === "__new") { return crearClienteRapido("#checkoutUsuario"); }

  const items = [...state.carrito.values()].map(({ producto, cantidad }) => ({
    productoId: producto.id, cantidad,
  }));

  $("#checkoutBtn").disabled = true;
  try {
    const pedido = await api.crearPedido({ usuarioId: Number(usuarioId), items });
    toast(`Pedido #${pedido.id} confirmado · ${money(pedido.total)}`, "ok");
    state.carrito.clear();
    renderCarrito();
    cerrarCarrito();
    await cargarProductos();      // refrescar stock
  } catch (err) {
    toast(err.message, "error");
    await cargarProductos();      // por si el stock cambió
  } finally {
    $("#checkoutBtn").disabled = state.carrito.size === 0;
  }
});

// =========================================================
//  USUARIOS (selectores)
// =========================================================
async function cargarUsuarios() {
  try {
    state.usuarios = await api.listarUsuarios();
  } catch { state.usuarios = []; }
  llenarSelectUsuarios("#checkoutUsuario");
  llenarSelectUsuarios("#historialUsuario");
}

function llenarSelectUsuarios(sel) {
  const el = $(sel);
  if (!el) return;
  const previo = el.value;
  el.innerHTML = state.usuarios
    .map(u => `<option value="${u.id}">${esc(u.nombre)}</option>`)
    .join("") + `<option value="__new">+ Nuevo cliente…</option>`;
  if (previo) el.value = previo;
}

async function crearClienteRapido(selDestino) {
  const nombre = prompt("Nombre del cliente:");
  if (!nombre) { resetSelectUsuario(selDestino); return; }
  const email = prompt("Email (opcional):") || null;
  try {
    const u = await api.crearUsuario({ nombre, email });
    await cargarUsuarios();
    $(selDestino).value = u.id;
    toast("Cliente creado", "ok");
  } catch (err) { toast(err.message, "error"); resetSelectUsuario(selDestino); }
}
function resetSelectUsuario(sel) {
  const el = $(sel);
  if (el && state.usuarios[0]) el.value = state.usuarios[0].id;
}

["#checkoutUsuario", "#historialUsuario"].forEach(sel => {
  $(sel).addEventListener("change", (e) => {
    if (e.target.value === "__new") crearClienteRapido(sel);
    else if (sel === "#historialUsuario") cargarHistorial();
  });
});

// =========================================================
//  PEDIDOS / HISTORIAL
// =========================================================
async function cargarHistorial() {
  const usuarioId = $("#historialUsuario").value;
  if (!usuarioId || usuarioId === "__new") return;
  try {
    const pedidos = await api.historialUsuario(usuarioId);
    renderHistorial(pedidos);
  } catch (err) { toast(err.message, "error"); }
}

function renderHistorial(pedidos) {
  const cont = $("#historialList");
  $("#historialEmpty").hidden = pedidos.length > 0;
  cont.innerHTML = "";

  const ESTADOS = ["PENDIENTE", "CONFIRMADO", "ENVIADO", "ENTREGADO", "CANCELADO"];

  pedidos.slice().reverse().forEach(p => {
    const div = document.createElement("div");
    div.className = "order";
    div.innerHTML = `
      <div class="order__head">
        <div>
          <span class="order__id">Pedido #${p.id}</span>
          <span class="badge badge--${p.estado}">${p.estado}</span>
        </div>
        <span class="order__date">${fecha(p.fecha)}</span>
        <span class="order__total">${money(p.total)}</span>
      </div>
      <div class="order__lines">
        ${p.lineas.map(l => `
          <div class="order__line">
            <span>${l.cantidad}× ${esc(l.productoNombre)}</span>
            <span class="mono">${money(l.subtotal)}</span>
          </div>`).join("")}
      </div>
      <div class="row row--end" style="margin-top:14px">
        <label class="field field--inline">
          <span class="field__label">Estado</span>
          <select data-estado="${p.id}">
            ${ESTADOS.map(e => `<option value="${e}" ${e === p.estado ? "selected" : ""}>${e}</option>`).join("")}
          </select>
        </label>
      </div>`;
    div.querySelector(`[data-estado="${p.id}"]`).addEventListener("change", async (e) => {
      try {
        await api.cambiarEstado(p.id, e.target.value);
        toast(`Pedido #${p.id} → ${e.target.value}`, "ok");
        cargarHistorial();
      } catch (err) { toast(err.message, "error"); }
    });
    cont.appendChild(div);
  });
}

// =========================================================
//  ADMIN — Tabs
// =========================================================
$$("#adminTabs .tab").forEach(t => {
  t.addEventListener("click", () => {
    $$("#adminTabs .tab").forEach(x => x.classList.toggle("is-active", x === t));
    $$(".tabpanel").forEach(p => (p.hidden = true));
    $(`#tab-${t.dataset.tab}`).hidden = false;
    if (t.dataset.tab === "productos") renderTablaProductos();
    if (t.dataset.tab === "categorias") renderCategorias();
    if (t.dataset.tab === "stock") cargarStockBajo();
  });
});

// ---- Admin: productos ----
function renderTablaProductos() {
  const tbody = $("#adminProductTable tbody");
  tbody.innerHTML = "";
  state.productos.forEach(p => {
    const tr = document.createElement("tr");
    tr.innerHTML = `
      <td>${p.id}</td>
      <td>${esc(p.nombre)}</td>
      <td><span class="tag">${p.tipo || "GENERICO"}</span></td>
      <td>${esc(p.categoria || "—")}</td>
      <td class="num">${money(p.precio)}</td>
      <td class="num">${p.stock}</td>
      <td class="actions">
        <button class="btn btn--sm" data-edit="${p.id}">Editar</button>
        <button class="btn btn--ghost btn--sm" data-del="${p.id}">Eliminar</button>
      </td>`;
    tr.querySelector(`[data-edit="${p.id}"]`).addEventListener("click", () => abrirModalProducto("editar", p));
    tr.querySelector(`[data-del="${p.id}"]`).addEventListener("click", () => eliminarProducto(p));
    tbody.appendChild(tr);
  });
}

async function eliminarProducto(p) {
  if (!confirm(`¿Eliminar "${p.nombre}"?`)) return;
  try {
    await api.eliminarProducto(p.id);
    toast("Producto eliminado", "ok");
    await cargarProductos();
    renderTablaProductos();
  } catch (err) { toast(err.message, "error"); }
}

// ---- Modal de producto ----
const modal = $("#productModal");

function abrirModalProducto(modo, producto = null) {
  $("#productForm").reset();
  $("#pf-id").value = producto?.id ?? "";
  $("#productModalTitle").textContent = modo === "editar" ? "Editar producto" : "Nuevo producto";

  // cargar opciones de categoría en el datalist
  $("#catOptions").innerHTML = state.categorias.map(c => `<option value="${esc(c.nombre)}">`).join("");

  const tipoSel = $("#pf-tipo");
  if (modo === "editar") {
    $("#pf-nombre").value = producto.nombre ?? "";
    $("#pf-descripcion").value = producto.descripcion ?? "";
    $("#pf-precio").value = producto.precio ?? "";
    $("#pf-stock").value = producto.stock ?? "";
    $("#pf-categoria").value = producto.categoria ?? "";
    $("#pf-imagen").value = producto.imagen ?? "";
    tipoSel.value = producto.tipo || "GENERICO";
    // El backend actualiza solo los campos base: no se puede cambiar el tipo al editar.
    tipoSel.disabled = true;
  } else {
    tipoSel.disabled = false;
    tipoSel.value = "GENERICO";
  }
  toggleCamposTipo();
  modal.hidden = false;
}

function cerrarModalProducto() { modal.hidden = true; }

function toggleCamposTipo() {
  const tipo = $("#pf-tipo").value;
  $("#pf-volumen-wrap").hidden = tipo !== "BEBIDA";
  $("#pf-vencimiento-wrap").hidden = tipo !== "COMIDA";
}
$("#pf-tipo").addEventListener("change", toggleCamposTipo);

$("#newProductBtn").addEventListener("click", () => abrirModalProducto("crear"));
$("#productModalClose").addEventListener("click", cerrarModalProducto);
$("#productCancel").addEventListener("click", cerrarModalProducto);
modal.addEventListener("click", (e) => { if (e.target === modal) cerrarModalProducto(); });

$("#productForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const id = $("#pf-id").value;
  const tipo = $("#pf-tipo").value;

  const body = {
    nombre: $("#pf-nombre").value.trim(),
    descripcion: $("#pf-descripcion").value.trim() || null,
    precio: parseFloat($("#pf-precio").value),
    stock: parseInt($("#pf-stock").value, 10),
    categoria: $("#pf-categoria").value.trim() || null,
    imagen: $("#pf-imagen").value.trim() || null,
  };

  try {
    if (id) {
      // edición: solo campos base (PUT)
      await api.actualizarProducto(id, body);
      toast("Producto actualizado", "ok");
    } else {
      // alta: incluir tipo y campos de la subclase
      body.tipo = tipo;
      if (tipo === "BEBIDA") body.volumenLitros = parseFloat($("#pf-volumen").value) || null;
      if (tipo === "COMIDA") body.fechaVencimiento = $("#pf-vencimiento").value || null;
      await api.crearProducto(body);
      toast("Producto creado", "ok");
    }
    cerrarModalProducto();
    await cargarProductos();
    renderTablaProductos();
  } catch (err) { toast(err.message, "error"); }
});

// ---- Admin: categorías ----
async function cargarCategorias() {
  try { state.categorias = await api.listarCategorias(); }
  catch { state.categorias = []; }
}
function renderCategorias() {
  const ul = $("#catList");
  ul.innerHTML = "";
  state.categorias.forEach(c => {
    const li = document.createElement("li");
    li.innerHTML = `
      <div>
        <span class="cat-list__name">${esc(c.nombre)}</span>
        ${c.descripcion ? `<div class="cat-list__desc">${esc(c.descripcion)}</div>` : ""}
      </div>
      <button class="btn btn--ghost btn--sm" data-delcat="${c.id}">Eliminar</button>`;
    li.querySelector(`[data-delcat="${c.id}"]`).addEventListener("click", async () => {
      if (!confirm(`¿Eliminar la categoría "${c.nombre}"?`)) return;
      try {
        await api.eliminarCategoria(c.id);
        await cargarCategorias();
        renderCategorias();
        toast("Categoría eliminada", "ok");
      } catch (err) { toast(err.message, "error"); }
    });
    ul.appendChild(li);
  });
}
$("#addCatBtn").addEventListener("click", async () => {
  const nombre = $("#catNombre").value.trim();
  if (!nombre) { toast("Poné un nombre", "error"); return; }
  const descripcion = $("#catDesc").value.trim() || null;
  try {
    await api.crearCategoria({ nombre, descripcion });
    $("#catNombre").value = ""; $("#catDesc").value = "";
    await cargarCategorias();
    renderCategorias();
    toast("Categoría agregada", "ok");
  } catch (err) { toast(err.message, "error"); }
});

// ---- Admin: stock bajo ----
async function cargarStockBajo() {
  const umbral = parseInt($("#umbralInput").value, 10) || 0;
  try {
    const lista = await api.stockBajo(umbral);
    const tbody = $("#stockTable tbody");
    tbody.innerHTML = "";
    $("#stockEmpty").hidden = lista.length > 0;
    lista.forEach(p => {
      const tr = document.createElement("tr");
      tr.innerHTML = `<td>${p.id}</td><td>${esc(p.nombre)}</td><td class="num">${p.stock}</td>`;
      tbody.appendChild(tr);
    });
  } catch (err) { toast(err.message, "error"); }
}
$("#umbralInput").addEventListener("input", debounce(cargarStockBajo, 400));

// =========================================================
//  CONEXIÓN / ARRANQUE
// =========================================================
function mostrarErrorConexion(err) {
  const banner = $("#connBanner");
  banner.hidden = false;
  banner.innerHTML =
    `No se pudo conectar con la API en <strong>${API_BASE}</strong>. ` +
    `Asegurate de que el backend de Spring Boot esté corriendo. (${esc(err.message)})`;
}

async function init() {
  await cargarCategorias();
  await cargarUsuarios();
  await cargarProductos();
}

document.addEventListener("keydown", (e) => {
  if (e.key === "Escape") { cerrarCarrito(); cerrarModalProducto(); }
});

init();
