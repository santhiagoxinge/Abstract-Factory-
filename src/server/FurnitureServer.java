package server;

import ai.AIDesignAgent;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.stream.Collectors;

/**
 * Servidor HTTP embebido para el Furniture Design Studio.
 * 
 * Usa com.sun.net.httpserver.HttpServer (built-in Java, sin dependencias externas).
 * 
 * Endpoints:
 * - GET  /              → Sirve index.html
 * - GET  /styles.css    → Sirve el CSS
 * - GET  /app.js        → Sirve el JavaScript
 * - POST /api/design    → Invoca al agente IA y devuelve los muebles creados
 * - GET  /api/styles    → Devuelve los estilos disponibles
 */
public class FurnitureServer {

    private static final int PORT = 8080;
    private static AIDesignAgent aiAgent;
    private static String frontendPath;

    public static void main(String[] args) throws Exception {
        // Obtener API key de Groq (de variable de entorno)
        String apiKey = System.getenv("GROQ_API_KEY");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║  AVISO: GROQ_API_KEY no detectada en el entorno.             ║");
            System.out.println("║  El servidor iniciará en modo Híbrido (Agente Heurístico +   ║");
            System.out.println("║  Soporte para ingresar API Key en la interfaz web).          ║");
            System.out.println("║                                                              ║");
            System.out.println("║  Para configurarla en el sistema:                            ║");
            System.out.println("║  Windows PS:    $env:GROQ_API_KEY=\"tu_api_key\"               ║");
            System.out.println("║  Windows CMD:   set GROQ_API_KEY=tu_api_key                  ║");
            System.out.println("║  Linux/Mac:     export GROQ_API_KEY=tu_api_key               ║");
            System.out.println("║                                                              ║");
            System.out.println("║  Obtén tu key gratis en: https://console.groq.com            ║");
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            apiKey = "";
        }

        aiAgent = new AIDesignAgent(apiKey);

        // Determinar la ruta del frontend
        frontendPath = determineFrontendPath();

        // Crear el servidor HTTP
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Registrar handlers
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/design", new DesignHandler());
        server.createContext("/api/styles", new StylesHandler());

        server.setExecutor(null); // Usar el executor por defecto
        server.start();

        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║   🪑  Furniture Design Studio - Servidor Iniciado            ║");
        System.out.println("║                                                              ║");
        System.out.println("║   URL:    http://localhost:" + PORT + "                             ║");
        System.out.println("║   IA:     Groq API (llama-3.3-70b-versatile) / Heurístico    ║");
        System.out.println("║   Estado: ✅ Conectado y listo en puerto " + PORT + "                ║");
        System.out.println("║                                                              ║");
        System.out.println("║   Abre tu navegador en http://localhost:" + PORT + "               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    /**
     * Determina la ruta del directorio frontend.
     */
    private static String determineFrontendPath() {
        // Intentar varias rutas relativas
        String[] possiblePaths = {
            "frontend",
            "../frontend",
            "../../frontend"
        };

        for (String path : possiblePaths) {
            File dir = new File(path);
            if (dir.exists() && dir.isDirectory()) {
                try {
                    return dir.getCanonicalPath();
                } catch (IOException e) {
                    return dir.getAbsolutePath();
                }
            }
        }

        // Si no encuentra, usar la ruta por defecto
        return "frontend";
    }

    /**
     * Handler para servir archivos estáticos del frontend.
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            // Mapear rutas a archivos
            if (path.equals("/") || path.equals("/index.html")) {
                path = "/index.html";
            }

            File file = new File(frontendPath + path);

            if (!file.exists() || !file.isFile()) {
                // Si no existe, servir index.html (SPA fallback)
                file = new File(frontendPath + "/index.html");
            }

            if (!file.exists()) {
                String notFound = "404 - Archivo no encontrado: " + path;
                exchange.sendResponseHeaders(404, notFound.length());
                OutputStream os = exchange.getResponseBody();
                os.write(notFound.getBytes());
                os.close();
                return;
            }

            // Determinar Content-Type
            String contentType = getContentType(path);
            exchange.getResponseHeaders().set("Content-Type", contentType);

            // Leer y enviar el archivo
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            exchange.sendResponseHeaders(200, fileBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(fileBytes);
            os.close();
        }

        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html; charset=UTF-8";
            if (path.endsWith(".css")) return "text/css; charset=UTF-8";
            if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (path.endsWith(".json")) return "application/json; charset=UTF-8";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".ico")) return "image/x-icon";
            return "text/plain; charset=UTF-8";
        }
    }

    /**
     * Handler para POST /api/design
     * Recibe los requisitos del usuario y usa el agente IA para diseñar muebles.
     */
    static class DesignHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Solo permitir POST
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String error = "{\"success\": false, \"error\": \"Método no permitido. Use POST.\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(405, error.getBytes("UTF-8").length);
                OutputStream os = exchange.getResponseBody();
                os.write(error.getBytes("UTF-8"));
                os.close();
                return;
            }

            // CORS headers
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

            // Leer el body de la petición
            String requestBody = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), "UTF-8"))
                    .lines().collect(Collectors.joining("\n"));

            System.out.println("[API] Petición recibida: " + requestBody);

            // Parsear los campos del JSON de entrada
            String tipoEspacio = extraerCampoJSON(requestBody, "tipoEspacio");
            String presupuesto = extraerCampoJSON(requestBody, "presupuesto");
            String ambiente = extraerCampoJSON(requestBody, "ambiente");
            String apiKey = extraerCampoJSON(requestBody, "apiKey");

            System.out.println("[API] Tipo: " + tipoEspacio + " | Presupuesto: " + presupuesto + " | Ambiente: " + ambiente);

            // Invocar al agente IA (con apiKey opcional)
            String resultado = aiAgent.disenarMuebles(tipoEspacio, presupuesto, ambiente, apiKey);

            System.out.println("[API] Resultado IA: " + resultado.substring(0, Math.min(200, resultado.length())) + "...");

            // Enviar respuesta
            byte[] responseBytes = resultado.getBytes("UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
        }

        /**
         * Extrae un campo de un JSON simple usando expresiones regulares robustas.
         */
        private String extraerCampoJSON(String json, String campo) {
            if (json == null || campo == null) return "";
            // Patrón para buscar "campo"\s*:\s*"([^"]*)" o variantes con comillas simples o sin comillas
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "[\"']?" + java.util.regex.Pattern.quote(campo) + "[\"']?\\s*[:=]\\s*[\"']?([^\"',}]+)[\"']?",
                java.util.regex.Pattern.CASE_INSENSITIVE
            );
            java.util.regex.Matcher matcher = pattern.matcher(json);
            if (matcher.find()) {
                String val = matcher.group(1).trim();
                // Limpiar posibles barras invertidas o comillas residuales
                if (val.startsWith("\"") || val.startsWith("'")) val = val.substring(1);
                if (val.endsWith("\"") || val.endsWith("'")) val = val.substring(0, val.length() - 1);
                return val.trim();
            }
            return "";
        }
    }

    /**
     * Handler para GET /api/styles
     * Devuelve los estilos disponibles.
     */
    static class StylesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");

            String response = "{"
                    + "\"estilos\": ["
                    + "  {"
                    + "    \"nombre\": \"Moderno\","
                    + "    \"descripcion\": \"Líneas limpias, formas geométricas, materiales como acero, vidrio y acrílico.\","
                    + "    \"materiales\": [\"Acero cromado\", \"Vidrio templado\", \"Aluminio anodizado\", \"Acrílico\"]"
                    + "  },"
                    + "  {"
                    + "    \"nombre\": \"Rústico\","
                    + "    \"descripcion\": \"Texturas naturales, tonos cálidos, materiales como madera maciza, mimbre y cerámica.\","
                    + "    \"materiales\": [\"Madera de roble\", \"Mimbre natural\", \"Cerámica artesanal\", \"Lino\"]"
                    + "  },"
                    + "  {"
                    + "    \"nombre\": \"Industrial\","
                    + "    \"descripcion\": \"Estética de fábrica, acabados raw, materiales como hierro forjado, hormigón y metal reciclado.\","
                    + "    \"materiales\": [\"Hierro forjado\", \"Hormigón pulido\", \"Metal reciclado\", \"Cable textil\"]"
                    + "  }"
                    + "]"
                    + "}";

            byte[] responseBytes = response.getBytes("UTF-8");
            exchange.sendResponseHeaders(200, responseBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(responseBytes);
            os.close();
        }
    }
}
