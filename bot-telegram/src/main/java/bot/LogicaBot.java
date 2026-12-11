package bot;

// ============================================================
//  LogicaBot.java  ->  EL ARCHIVO DEL ALUMNO
//  Aqui va la logica de TU bot. La diferencia con otros bots:
//  este bot NO trae los datos adentro. Cada respuesta se la
//  pregunta a TU API usando ClienteApi, y el JSON que vuelve
//  se acomoda como texto para Telegram.
//
//  Ya trae UN comando resuelto como ejemplo: listar.
//  Ese ejemplo espera que tu API responda un arreglo de
//  objetos con los campos id y nombre, asi:
//
//      [ {"id": 1, "nombre": "Ejemplo"}, ... ]
//
//  Si tu API usa otros nombres de campo u otras rutas,
//  ajustas las lineas marcadas y listo.
//
//  Tu trabajo en este archivo:
//    1. Cambiar la ruta del ejemplo por la ruta de TU recurso.
//    2. Completar el comando buscar (patron marcado abajo).
//    3. Completar el comando agregar (patron marcado abajo).
//    4. Escribir el menu con TUS comandos.
// ============================================================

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
            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }
            return "No entendi. Escribe menu para ver lo que puedo hacer.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que este en linea e intentalo de nuevo.";
        }
    }

    // Escribe aqui TUS comandos, como los va a escribir el usuario.
    private String menu() {
        return "Hola, soy tu bot. Esto puedo hacer:\n"
                + "- listar: ver todos los elementos de mi API\n"
                + "- buscar 1: ver un elemento por su id\n"
                + "- agregar ...: crear un elemento nuevo";
    }

    // --------------------------------------------------------
    //  EJEMPLO RESUELTO: listar
    //  Patron: pedir el JSON con ClienteApi, recorrer el
    //  arreglo y armar el texto linea por linea.
    // --------------------------------------------------------
    private String listar() throws Exception {
        // Esta es la ruta de ejemplo que trae la API esqueleto.
        // -> AJUSTA: cuando construyas la tuya, pon aqui la ruta de TU recurso
        //    (ej. /api/libros, /api/mascotas).
        String json = api.get("/api/recurso");
        if (json == null) {
            // La API respondio 404: esa ruta no existe en TU API.
            return "La API no encontro esa ruta. Revisa que la ruta de listar sea la de tu API.";
        }
        JSONArray elementos = new JSONArray(json);

        StringBuilder sb = new StringBuilder("Elementos:\n");
        for (int i = 0; i < elementos.length(); i++) {
            JSONObject e = elementos.getJSONObject(i);
            // -> AJUSTA: los campos de TU objeto
            sb.append(e.getInt("id")).append(". ")
              .append(e.getString("nombre"));
            // El ejemplo trae precio y precioFinal (ese ultimo lo
            // calculo el servicio auxiliar y la API lo incluyo).
            if (e.has("precio")) {
                sb.append(" $").append(e.getInt("precio"));
            }
            if (e.has("precioFinal") && e.has("precio")
                    && e.getInt("precioFinal") != e.getInt("precio")) {
                sb.append(" -> $").append(e.getInt("precioFinal"));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    // --------------------------------------------------------
    //  TU TURNO: buscar
    //  El usuario escribe: buscar 1
    //  Pasos:
    //    1. Separa el texto con split(" ") y toma el id.
    //    2. Pide api.get("/api/recurso/" + id)  (la ruta de ejemplo; ajusta a la tuya).
    //    3. Si ClienteApi devuelve null, la API respondio 404:
    //       contesta que no se encontro.
    //    4. Si hay JSON, leelo con new JSONObject(json) y
    //       arma el texto con los datos, como en listar.
    // --------------------------------------------------------
    private String buscar(String texto) throws Exception {
        // TODO: completa este metodo con los pasos de arriba.
        return "Comando buscar: todavia no implementado.";
    }

    // --------------------------------------------------------
    //  TU TURNO: agregar
    //  Define UN formato simple y escribelo en tu menu,
    //  por ejemplo:  agregar Nombre, 250, 1
    //  Pasos:
    //    1. Quita la palabra agregar y separa los datos
    //       con split(",").
    //    2. Arma el JSON con new JSONObject() y put(...)
    //       por cada campo.
    //    3. Manda api.post("/api/recurso", json.toString())
    //       (tu ruta). ClienteApi ya pone el Basic Auth solo,
    //       leyendo tu archivo credenciales.txt.
    //    4. Segun el codigo que devuelva, contesta:
    //       201 -> se creo; 401 -> credenciales malas;
    //       400 -> datos malos o incompletos.
    // --------------------------------------------------------
    private String agregar(String texto) throws Exception {
        // TODO: completa este metodo con los pasos de arriba.
        return "Comando agregar: todavia no implementado.";
    }
}
