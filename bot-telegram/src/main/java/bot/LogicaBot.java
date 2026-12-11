package bot;

import org.json.JSONArray;
import org.json.JSONObject;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("/start")) {
                return menu();
            }
            if (minusculas.equals("listar")) {
                return listar();
            }
            if (minusculas.startsWith("buscar")) {
                return buscar(texto);
            }
            if (minusculas.equals("categorias")) {
                return categorias();
            }
            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }
            return "No entendi. Escribe menu para ver los comandos disponibles.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que el servicio este en linea e intentalo de nuevo.";
        }
    }

    private String menu() {
        return "Tienda en Linea - Comandos disponibles:\n"
                + "- listar : ver todos los productos\n"
                + "- buscar <id> : ver detalle de un producto (ej. buscar 1)\n"
                + "- categorias : ver categorias con sus productos\n"
                + "- agregar Nombre, Precio, CategoriaId : crear producto (ej. agregar Mouse Gamer, 500, 1)";
    }

    private String listar() throws Exception {
        String json = api.get("/api/productos");
        if (json == null) {
            return "No se encontro la ruta de productos en la API.";
        }
        JSONArray productos = new JSONArray(json);
        if (productos.isEmpty()) {
            return "No hay productos registrados todavia.";
        }

        StringBuilder sb = new StringBuilder("Lista de Productos:\n");
        for (int i = 0; i < productos.length(); i++) {
            JSONObject p = productos.getJSONObject(i);
            sb.append(p.getInt("id")).append(". ")
              .append(p.getString("nombre"))
              .append(" [").append(p.getString("categoria")).append("] - $")
              .append(p.getDouble("precio"));

            if (!p.isNull("precioFinal") && !p.isNull("porcentajeDescuento")) {
                int desc = p.getInt("porcentajeDescuento");
                double finalPrice = p.getDouble("precioFinal");
                if (desc > 0) {
                    sb.append(" -> Con ").append(desc).append("% desc: $").append(finalPrice);
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String buscar(String texto) throws Exception {
        String[] partes = texto.split("\\s+");
        if (partes.length < 2) {
            return "Uso correcto: buscar <id> (ejemplo: buscar 1)";
        }

        int id;
        try {
            id = Integer.parseInt(partes[1]);
        } catch (NumberFormatException e) {
            return "El ID debe ser un numero entero. Ejemplo: buscar 1";
        }

        String json = api.get("/api/productos/" + id);
        if (json == null) {
            return "No existe ningun producto con el ID " + id + ".";
        }

        JSONObject p = new JSONObject(json);
        StringBuilder sb = new StringBuilder("Detalle del Producto:\n");
        sb.append("ID: ").append(p.getInt("id")).append("\n")
          .append("Nombre: ").append(p.getString("nombre")).append("\n")
          .append("Categoria: ").append(p.getString("categoria")).append("\n")
          .append("Precio original: $").append(p.getDouble("precio")).append("\n");

        if (!p.isNull("precioFinal") && !p.isNull("porcentajeDescuento")) {
            sb.append("Descuento aplicado: ").append(p.getInt("porcentajeDescuento")).append("%\n")
              .append("Precio final: $").append(p.getDouble("precioFinal"));
        } else {
            sb.append("Descuento: No disponible en este momento");
        }
        return sb.toString();
    }

    private String categorias() throws Exception {
        String json = api.get("/api/categorias");
        if (json == null) {
            return "No se encontro la ruta de categorias en la API.";
        }
        JSONArray lista = new JSONArray(json);
        if (lista.isEmpty()) {
            return "No hay categorias registradas todavia.";
        }

        StringBuilder sb = new StringBuilder("Categorias y sus Productos:\n");
        for (int i = 0; i < lista.length(); i++) {
            JSONObject cat = lista.getJSONObject(i);
            sb.append("\n[").append(cat.getInt("id")).append("] ")
              .append(cat.getString("nombre")).append(":\n");

            JSONArray prods = cat.getJSONArray("productos");
            if (prods.isEmpty()) {
                sb.append("   (Sin productos)\n");
            } else {
                for (int j = 0; j < prods.length(); j++) {
                    JSONObject p = prods.getJSONObject(j);
                    sb.append("   - #").append(p.getInt("id")).append(" ")
                      .append(p.getString("nombre")).append(" ($").append(p.getDouble("precio")).append(")\n");
                }
            }
        }
        return sb.toString();
    }

    private String agregar(String texto) throws Exception {
        String contenido = texto.substring(7).trim(); // Quita la palabra "agregar"
        String[] datos = contenido.split(",");

        if (datos.length != 3) {
            return "Formato incorrecto. Usa:\nagregar Nombre, Precio, CategoriaId\nEjemplo: agregar Teclado Mecanico, 850, 1";
        }

        String nombre = datos[0].trim();
        double precio;
        long categoriaId;

        try {
            precio = Double.parseDouble(datos[1].trim());
            categoriaId = Long.parseLong(datos[2].trim());
        } catch (NumberFormatException e) {
            return "El precio y el ID de categoria deben ser numericos. Ejemplo: agregar Teclado, 850, 1";
        }

        JSONObject json = new JSONObject();
        json.put("nombre", nombre);
        json.put("precio", precio);
        json.put("categoriaId", categoriaId);

        int status = api.post("/api/productos", json.toString());

        if (status == 201) {
            return "Producto '" + nombre + "' creado correctamente.";
        } else if (status == 401) {
            return "Error 401: Credenciales invalidas en credenciales.txt.";
        } else if (status == 400) {
            return "Error 400: Datos invalidos o el ID de categoria " + categoriaId + " no existe.";
        } else {
            return "La API respondio con codigo inesperado: " + status;
        }
    }
}