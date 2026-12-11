# Tienda en Línea — Proyecto Integrador Web

Sistema distribuido compuesto por tres servicios comunicados vía HTTP: un **Servicio Auxiliar** en Node.js para el cálculo de descuentos por categoría, un **Servicio Principal** en Spring Boot con persistencia en MySQL y seguridad Basic Auth, y un **Bot de Telegram** en Java ejecutado de forma local.

## URLs Desplegadas en la Nube (Railway)

- **Servicio Principal (Spring Boot + MySQL):** `https://content-patience-production-260efb80.up.railway.app`
- **Servicio Auxiliar (Node.js + Express):** `https://tienda-integradora-web-production.up.railway.app`
- **Bot de Telegram:** `@test_carloswebbot`

---

## Reglas de Descuento (Servicio Auxiliar)

El servicio auxiliar (`GET /api/descuento?precio={valor}&categoria={nombre}`) aplica los siguientes porcentajes sin base de datos:

| Categoría | Descuento |
| :--- | :---: |
| `Videojuegos` | 25% |
| `Ropa` | 20% |
| `Electronica` | 15% |
| `Hogar` | 10% |
| `Libros` | 5% |
| *Otras categorías* | 0% |

*Tolerancia a fallos:* Si el servicio auxiliar no responde, el servicio principal captura la excepción y devuelve el producto con `porcentajeDescuento: null` y `precioFinal: null` sin interrumpir la operación.

---

## Endpoints del Servicio Principal

| Método | Ruta | Acceso | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/productos` | Público | Lista todos los productos con su descuento calculado | `200` |
| `GET` | `/api/productos/{id}` | Público | Consulta el detalle de un producto por ID | `200`, `404` |
| `GET` | `/api/categorias` | Público | Lista las categorías con sus productos asociados (1:N) | `200` |
| `POST` | `/api/productos` | Basic Auth | Crea un nuevo producto asociado a una categoría | `201`, `400`, `401` |

### Credenciales de Prueba (Basic Auth)
- **Usuario:** `admin`
- **Contraseña:** `12345`

---

## Ejecución Local del Bot de Telegram

1. Entra a la carpeta `bot-telegram/`.
2. Crea el archivo `token.txt` con el token generado por `@BotFather` en una sola línea.
3. Crea el archivo `credenciales.txt` con el formato `usuario:contraseña` (`admin:12345`).
4. Verifica que `URL_BASE` en `src/main/java/bot/ClienteApi.java` apunte a `https://content-patience-production-260efb80.up.railway.app`.
5. Ejecuta la clase `bot.Main`.

### Comandos disponibles en Telegram
- `menu` — Muestra la lista de comandos.
- `listar` — Consulta todos los productos y sus precios con descuento.
- `buscar <id>` — Muestra el detalle de un producto específico.
- `categorias` — Muestra las categorías y sus productos.
- `agregar Nombre, Precio, CategoriaId` — Registra un nuevo producto usando Basic Auth.