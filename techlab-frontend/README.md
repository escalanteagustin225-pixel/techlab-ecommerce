# TechLab Almacén — Frontend

Tienda online (e-commerce) en **HTML + CSS + JavaScript puro**, sin frameworks,
que consume la API REST del back-end de Java (Spring Boot).

Estética: almacén de barrio, minimalista. Los precios y el carrito usan
tipografía monoespaciada, con aire de **ticket** de kiosco.

---

## Qué incluye

- **Tienda**: grilla de productos, búsqueda por nombre, filtro por categoría,
  agregar al carrito (respeta el stock).
- **Carrito** (panel lateral): editar cantidades, total en vivo, elegir cliente
  y realizar el pedido (`POST /api/pedidos`). Si falta stock, muestra el mensaje
  de error del backend.
- **Pedidos**: historial por cliente con estados (badge de color) y cambio de
  estado (pendiente → confirmado → enviado → entregado → cancelado).
- **Administración**:
  - *Productos*: tabla con alta (modal), edición y baja. El alta permite crear
    Genérico, Bebida (volumen) o Comida (vencimiento).
  - *Categorías*: alta y baja.
  - *Stock bajo*: lista de productos por debajo de un umbral.

---

## Cómo ejecutarlo

> El frontend necesita que el **back-end esté corriendo** en
> `http://localhost:8080` (ver el README del proyecto Java).

1. Levantá el back-end: `mvn spring-boot:run`.
2. Abrí este frontend con un servidor estático (no con doble clic, por el CORS y
   los módulos). Lo más fácil:
   - **VS Code** → extensión *Live Server* → clic derecho en `index.html` →
     "Open with Live Server".
   - O por consola, dentro de esta carpeta:
     ```bash
     python -m http.server 5500
     ```
     y entrá a `http://localhost:5500`.

El back-end ya tiene habilitado CORS para aceptar estas peticiones.

---

## Configuración

La URL de la API está en `js/api.js`:

```js
const API_BASE = "http://localhost:8080/api";
```

Cambiala si tu back-end corre en otro puerto o lo subís a un servidor.

---

## Sobre GitHub Pages

La consigna menciona GitHub Pages. Este frontend es 100% estático, así que se
puede publicar ahí sin problema. **Ojo:** GitHub Pages sirve el HTML/JS, pero el
back-end Java sigue corriendo aparte. Si publicás el front en Pages, la API en
`localhost` solo va a responder en tu propia máquina; para que funcione para
cualquiera tendrías que hospedar el back-end en algún servidor y actualizar
`API_BASE`. Para la entrega y la demo, correr todo en local alcanza.

---

## Estructura

```
techlab-frontend/
├── index.html        -> estructura y vistas (Tienda / Pedidos / Admin)
├── css/styles.css    -> estilos (tokens, diseño minimalista)
└── js/
    ├── api.js        -> llamadas a la API REST
    └── app.js        -> lógica: tienda, carrito, pedidos, admin
```
