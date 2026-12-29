# TechLab E-commerce

Tienda online completa: API REST en **Java 17 + Spring Boot 3.3** y frontend en **HTML, CSS y JavaScript**.
Trabajo final del curso Backend Java de Talento Tech.

**Demo:** https://techlab-ecommerce.onrender.com (la primera carga puede tardar hasta dos minutos)

- `techlab-ecommerce/`: la API (productos, categorías, usuarios y pedidos).
- `techlab-frontend/`: la tienda que la consume.
- `Dockerfile` y `render.yaml`: publican las dos partes como un solo servicio.

En local usa **MySQL** (ver el README de cada carpeta). La demo pública usa el perfil `demo`,
con H2 en memoria: los datos vuelven a los de ejemplo cada vez que el servidor se reinicia.
