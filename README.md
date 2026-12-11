# Tienda en Linea - Proyecto Integrador Web

Proyecto web distribuido formado por tres componentes conectados por HTTP: un servicio auxiliar en Node.js para calcular descuentos por categoria, una API principal en Spring Boot con base de datos MySQL y autenticacion Basic Auth, y un bot de Telegram en Java ejecutado de forma local.

## Servicios desplegados (Railway)

* **Servicio Principal (Spring Boot + MySQL):** https://content-patience-production-260efb80.up.railway.app
* **Servicio Auxiliar (Node.js + Express):** https://tienda-integradora-web-production.up.railway.app
* **Bot de Telegram:** @test_carloswebbot

## Reglas de descuento (Servicio Auxiliar)

El servicio auxiliar recibe `GET /api/descuento?precio={valor}&categoria={nombre}` y calcula el descuento en memoria sin base de datos:

| Categoria | Descuento |
|---|---|
| Videojuegos | 25% |
| Ropa | 20% |
| Electronica | 15% |
| Hogar | 10% |
| Libros | 5% |
| Otras categorias | 0% |

Si el servicio auxiliar llega a fallar o no responde, el servicio principal captura el error y devuelve el producto con `porcentajeDescuento: null` y `precioFinal: null` sin detener la aplicacion.

## Endpoints del Servicio Principal

| Metodo | Ruta | Acceso | Descripcion | Codigos HTTP |
|---|---|---|---|---|
| GET | `/api/productos` | Publico | Lista todos los productos con descuento | 200 |
| GET | `/api/productos/{id}` | Publico | Obtiene el detalle de un producto | 200, 404 |
| GET | `/api/categorias` | Publico | Lista las categorias con sus productos (1:N) | 200 |
| POST | `/api/productos` | Basic Auth | Crea un nuevo producto | 201, 400, 401 |

### Credenciales Basic Auth
* **Usuario:** `admin`
* **Contrasena:** `12345`

## Ejecucion local del Bot de Telegram

1. Ir a la carpeta `bot-telegram/`.
2. Crear el archivo `token.txt` con el token generado en `@BotFather`.
3. Crear el archivo `credenciales.txt` con el formato `admin:12345`.
4. Confirmar que `URL_BASE` en `src/main/java/bot/ClienteApi.java` apunte a `https://content-patience-production-260efb80.up.railway.app`.
5. Ejecutar `bot.Main`.

### Comandos en Telegram
* `menu`: muestra los comandos disponibles.
* `listar`: lista todos los productos con su precio final.
* `buscar <id>`: muestra el detalle de un producto por ID.
* `categorias`: muestra las categorias y sus productos asociados.
* `agregar Nombre, Precio, CategoriaId`: registra un producto nuevo usando Basic Auth.