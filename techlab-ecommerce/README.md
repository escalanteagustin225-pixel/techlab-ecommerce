# TechLab E-commerce API — Proyecto Final Back-End Java

API RESTful en **Java 17 + Spring Boot 3.3 + MySQL** para un sistema de e-commerce.
Gestiona productos, categorías, usuarios y pedidos, con validación de stock,
excepciones personalizadas, herencia/polimorfismo y organización en paquetes.

---

## 1. Requisitos previos

- **JDK 17** o superior (`java -version` para verificar).
- **Maven** (o usar el IDE; IntelliJ ya lo trae).
- **MySQL Server** corriendo en `localhost:3306`.
  - Por defecto se conecta con usuario `root` / contraseña `root`. Si tu MySQL
    usa otra contraseña, cambiala en `src/main/resources/application.properties`.
  - No hace falta crear la base a mano: se crea sola (`createDatabaseIfNotExist=true`).

> **¿No querés instalar MySQL para probar?** En `application.properties` está
> comentada una configuración de **H2 en memoria**. Comentás el bloque de MySQL,
> descomentás el de H2 y la app corre sin base externa.

---

## 2. Cómo ejecutar

Desde la carpeta del proyecto:

```bash
mvn spring-boot:run
```

O desde IntelliJ: abrir el proyecto (reconoce el `pom.xml`) y ejecutar
`TechlabEcommerceApplication`.

La API queda en **http://localhost:8080**. Al arrancar carga datos de ejemplo
(3 categorías, 3 productos y 1 usuario).

---

## 3. Arquitectura y paquetes

```
com.techlab
├── config        -> CORS y carga de datos iniciales (DataSeeder)
├── productos     -> Producto (base), Bebida, Comida, repo, service, controller
├── categorias    -> Categoria + repo/service/controller
├── usuarios      -> Usuario + repo/service/controller
├── pedidos       -> Pedido, LineaPedido, EstadoPedido, repo/service/controller + dto
└── excepciones   -> StockInsuficienteException, RecursoNoEncontradoException,
                     GlobalExceptionHandler, ErrorResponse
```

Patrón en capas: **Controller** (recibe HTTP) → **Service** (lógica de negocio)
→ **Repository** (acceso a datos con Spring Data JPA).

---

## 4. Endpoints principales

### Productos
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/productos` | Lista todos |
| GET | `/api/productos?nombre=coca` | Busca por nombre |
| GET | `/api/productos/{id}` | Detalle individual |
| GET | `/api/productos/catalogo` | Descripciones polimórficas |
| GET | `/api/productos/stock-bajo?umbral=5` | Alerta de stock mínimo |
| POST | `/api/productos` | Crea producto (o Bebida/Comida con campo `tipo`) |
| PUT | `/api/productos/{id}` | Actualiza completo |
| PATCH | `/api/productos/{id}/precio-stock?precio=...&stock=...` | Actualiza precio/stock |
| DELETE | `/api/productos/{id}` | Elimina |

### Categorías
`GET/POST /api/categorias`, `GET/PUT/DELETE /api/categorias/{id}`

### Usuarios
`GET/POST /api/usuarios`, `GET /api/usuarios/{id}`

### Pedidos
| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/pedidos` | Crea pedido (valida stock, lo descuenta, calcula total) |
| GET | `/api/pedidos` | Lista todos |
| GET | `/api/pedidos/{id}` | Detalle |
| PATCH | `/api/pedidos/{id}/estado` | Cambia estado |
| GET | `/api/usuarios/{id}/pedidos` | Historial del usuario |

---

## 5. Ejemplos de cuerpos JSON

**Crear un producto genérico** — `POST /api/productos`
```json
{
  "nombre": "Teclado mecánico",
  "descripcion": "Switches rojos, retroiluminado",
  "precio": 45000,
  "categoria": "Tecnologia",
  "imagen": "https://picsum.photos/seed/teclado/300",
  "stock": 10
}
```

**Crear una Bebida (subclase, herencia)** — `POST /api/productos`
```json
{
  "tipo": "BEBIDA",
  "nombre": "Agua mineral 2L",
  "precio": 1200,
  "categoria": "Bebidas",
  "stock": 30,
  "volumenLitros": 2.0
}
```

**Crear un pedido** — `POST /api/pedidos`
```json
{
  "usuarioId": 1,
  "items": [
    { "productoId": 2, "cantidad": 3 },
    { "productoId": 3, "cantidad": 1 }
  ]
}
```

**Cambiar estado** — `PATCH /api/pedidos/1/estado`
```json
{ "estado": "CONFIRMADO" }
```

Si se pide más stock del disponible, la API responde **400** con
`StockInsuficienteException` y un mensaje claro.

---

## 6. Cómo se cumple cada requisito técnico

- **Tipos y operadores**: `int` (cantidades/IDs), `double` (precios), `String`
  (nombres), `boolean` (`hayStockSuficiente`). Operadores en cálculo de total y validaciones.
- **Colecciones**: `ArrayList<LineaPedido>` en `Pedido`, `List<Producto>` en consultas.
- **POO y colaboración de clases**: `Producto`, `Pedido`, `LineaPedido`, y servicios
  (`ProductoService`, `PedidoService`) que colaboran entre sí.
- **Herencia / Polimorfismo**: `Bebida` y `Comida` extienden `Producto`; el método
  `descripcionDetallada()` se sobrescribe (visible en `GET /api/productos/catalogo`).
- **Excepciones**: `try/catch` (en `ProductoService.actualizarPrecioYStock`, captura
  `NumberFormatException`), excepción personalizada `StockInsuficienteException`, y
  manejo global en `GlobalExceptionHandler`.
- **Paquetes/módulos**: `com.techlab.productos`, `com.techlab.pedidos`,
  `com.techlab.excepciones`, etc.
- **Base de datos relacional**: MySQL + JPA/Hibernate; relaciones
  `Pedido 1—N LineaPedido N—1 Producto` y `Pedido N—1 Usuario`.

---

## 7. Probar la API

Está incluido el archivo `peticiones.http`: si usás IntelliJ o la extensión
*REST Client* de VS Code, podés ejecutar las peticiones con un clic. También
funciona con Postman o Insomnia importando las rutas de arriba.

---

## Nota de diseño

`Producto.categoria` se modela como `String` (coincide con el JSON del enunciado)
y, además, existe una entidad `Categoria` independiente con su propio CRUD para
cumplir el menú "Gestionar Categorías". Si tu profe pide que el producto referencie
la categoría por clave foránea, se puede cambiar a `@ManyToOne Categoria` sin tocar
el resto de la arquitectura.
