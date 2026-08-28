package ai;

import factory.FurnitureFactory;
import factory.ModernFactory;
import factory.RusticFactory;
import factory.IndustrialFactory;
import interfaces.Silla;
import interfaces.Mesa;
import interfaces.Lampara;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Agente de Inteligencia Artificial para el Diseño de Muebles.
 * 
 * Este agente se conecta a la API de Groq (modelo llama-3.3-70b-versatile)
 * para analizar los requisitos del usuario y decidir automáticamente:
 * 
 * 1. Qué estilo de muebles es el más adecuado
 * 2. Seleccionar la fábrica concreta (Abstract Factory pattern)
 * 3. Construir los 3 productos de la familia seleccionada
 * 
 * NO es un chatbot — es un agente de decisión que usa IA para
 * automatizar la selección de fábricas en el patrón Abstract Factory.
 */
public class AIDesignAgent {

    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";
    private final String apiKey;
    private final HttpClient httpClient;

    /**
     * Constructor del agente IA.
     * @param apiKey La API key de Groq (comienza con gsk_)
     */
    public AIDesignAgent(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    /**
     * Analiza los requisitos del usuario usando IA y construye los muebles automáticamente.
     * 
     * @param tipoEspacio  Tipo de espacio (ej: "sala", "oficina", "comedor", "dormitorio")
     * @param presupuesto  Rango de presupuesto (ej: "bajo", "medio", "alto")
     * @param ambiente     Ambiente deseado (ej: "acogedor", "elegante", "profesional")
     * @return JSON string con el resultado completo (estilo, razón, muebles creados)
     */
    public String disenarMuebles(String tipoEspacio, String presupuesto, String ambiente) {
        return disenarMuebles(tipoEspacio, presupuesto, ambiente, null);
    }

    /**
     * Analiza los requisitos del usuario usando IA (con posible override de API Key) y construye los muebles.
     */
    public String disenarMuebles(String tipoEspacio, String presupuesto, String ambiente, String apiKeyOverride) {
        try {
            String activeKey = (apiKeyOverride != null && !apiKeyOverride.trim().isEmpty()) 
                    ? apiKeyOverride.trim() 
                    : this.apiKey;

            String estiloSeleccionado;
            String razonIA;

            if (activeKey != null && !activeKey.trim().isEmpty() && !activeKey.equals("DEMO_MODE")) {
                try {
                    // Paso 1: Consultar a Groq API
                    String iaContent = consultarIA_raw(tipoEspacio, presupuesto, ambiente, activeKey);
                    estiloSeleccionado = extraerEstilo(iaContent);
                    razonIA = extraerRazon(iaContent);
                    System.out.println("[AIDesignAgent - Groq API] IA decidió: " + estiloSeleccionado);
                    System.out.println("[AIDesignAgent - Groq API] Razón: " + razonIA);
                } catch (Exception apiEx) {
                    System.out.println("[AIDesignAgent] Groq API error (" + apiEx.getMessage() + "). Usando agente heurístico...");
                    estiloSeleccionado = inferirEstiloHeuristico(tipoEspacio, presupuesto, ambiente);
                    razonIA = generarRazonHeuristica(estiloSeleccionado, tipoEspacio, presupuesto, ambiente);
                }
            } else {
                // Modo heurístico inteligente si no hay API Key configurada
                System.out.println("[AIDesignAgent] Modo Agente Heurístico (sin API key de Groq)");
                estiloSeleccionado = inferirEstiloHeuristico(tipoEspacio, presupuesto, ambiente);
                razonIA = generarRazonHeuristica(estiloSeleccionado, tipoEspacio, presupuesto, ambiente);
            }

            // Paso 2: Seleccionar la fábrica concreta según la decisión de la IA (Abstract Factory)
            FurnitureFactory factory = seleccionarFabrica(estiloSeleccionado);

            // Paso 3: Usar la fábrica para construir los productos de la familia
            Silla silla = factory.crearSilla();
            Mesa mesa = factory.crearMesa();
            Lampara lampara = factory.crearLampara();

            System.out.println("[AIDesignAgent] Muebles construidos: " + silla.getName() + ", " + mesa.getName() + ", " + lampara.getName());

            // Paso 4: Construir la respuesta JSON
            return construirRespuestaJSON(factory, silla, mesa, lampara, razonIA, tipoEspacio, presupuesto, ambiente);

        } catch (Exception e) {
            return construirErrorJSON(e.getMessage());
        }
    }

    /**
     * Selecciona la fábrica concreta basándose en la decisión de la IA.
     * Este es el corazón del patrón Abstract Factory: la selección del factory.
     */
    private FurnitureFactory seleccionarFabrica(String estilo) {
        switch (estilo.toLowerCase().trim()) {
            case "moderno":
                return new ModernFactory();
            case "rustico":
            case "rústico":
                return new RusticFactory();
            case "industrial":
                return new IndustrialFactory();
            default:
                // Fallback a Moderno si la IA devuelve algo inesperado
                System.out.println("[AIDesignAgent] Estilo no reconocido: '" + estilo + "'. Usando Moderno como fallback.");
                return new ModernFactory();
        }
    }

    /**
     * Extrae el campo "content" de la respuesta JSON de Groq API.
     */
    private String extraerContenido(String groqResponse) {
        // Buscar "content":" en la respuesta
        int contentIdx = groqResponse.indexOf("\"content\":");
        if (contentIdx == -1) {
            throw new RuntimeException("No se encontró 'content' en la respuesta de Groq");
        }

        // Encontrar el inicio del valor del content
        int startQuote = groqResponse.indexOf("\"", contentIdx + 10);
        if (startQuote == -1) {
            throw new RuntimeException("Formato de respuesta inválido");
        }

        // Encontrar el final del string, manejando caracteres escapados
        int endQuote = startQuote + 1;
        while (endQuote < groqResponse.length()) {
            if (groqResponse.charAt(endQuote) == '\\') {
                endQuote += 2; // Saltar el caracter escapado
            } else if (groqResponse.charAt(endQuote) == '"') {
                break;
            } else {
                endQuote++;
            }
        }

        String content = groqResponse.substring(startQuote + 1, endQuote);
        // Desescapar caracteres
        content = content.replace("\\n", "\n")
                         .replace("\\\"", "\"")
                         .replace("\\\\", "\\");

        return content.trim();
    }

    /**
     * Extrae el campo "estilo" del JSON devuelto por la IA.
     */
    private String extraerEstilo(String iaResponse) {
        // Limpiar posible markdown wrapping
        String cleaned = iaResponse.trim();
        if (cleaned.startsWith("```")) {
            int firstNewline = cleaned.indexOf('\n');
            int lastBacktick = cleaned.lastIndexOf("```");
            if (firstNewline != -1 && lastBacktick > firstNewline) {
                cleaned = cleaned.substring(firstNewline + 1, lastBacktick).trim();
            }
        }

        // Buscar "estilo" en el JSON
        int estiloIdx = cleaned.indexOf("\"estilo\"");
        if (estiloIdx == -1) {
            // Intentar con 'estilo' (comillas simples)
            estiloIdx = cleaned.indexOf("'estilo'");
        }
        if (estiloIdx == -1) {
            throw new RuntimeException("La IA no devolvió un campo 'estilo'. Respuesta: " + cleaned);
        }

        // Encontrar el valor después de ":"
        int colonIdx = cleaned.indexOf(":", estiloIdx);
        int valueStart = -1;
        char quoteChar = '"';

        for (int i = colonIdx + 1; i < cleaned.length(); i++) {
            if (cleaned.charAt(i) == '"' || cleaned.charAt(i) == '\'') {
                valueStart = i + 1;
                quoteChar = cleaned.charAt(i);
                break;
            }
        }

        if (valueStart == -1) {
            throw new RuntimeException("No se pudo extraer el valor de 'estilo'");
        }

        int valueEnd = cleaned.indexOf(quoteChar, valueStart);
        if (valueEnd == -1) {
            throw new RuntimeException("No se pudo extraer el valor de 'estilo'");
        }

        return cleaned.substring(valueStart, valueEnd).trim();
    }

    /**
     * Extrae el campo "razon" del JSON devuelto por la IA.
     */
    private String extraerRazon(String iaResponse) {
        try {
            String cleaned = iaResponse.trim();
            if (cleaned.startsWith("```")) {
                int firstNewline = cleaned.indexOf('\n');
                int lastBacktick = cleaned.lastIndexOf("```");
                if (firstNewline != -1 && lastBacktick > firstNewline) {
                    cleaned = cleaned.substring(firstNewline + 1, lastBacktick).trim();
                }
            }

            int razonIdx = cleaned.indexOf("\"razon\"");
            if (razonIdx == -1) razonIdx = cleaned.indexOf("\"razón\"");
            if (razonIdx == -1) razonIdx = cleaned.indexOf("'razon'");
            if (razonIdx == -1) return "El agente IA seleccionó el estilo más adecuado basándose en tus requisitos.";

            int colonIdx = cleaned.indexOf(":", razonIdx);
            int valueStart = -1;
            char quoteChar = '"';

            for (int i = colonIdx + 1; i < cleaned.length(); i++) {
                if (cleaned.charAt(i) == '"' || cleaned.charAt(i) == '\'') {
                    valueStart = i + 1;
                    quoteChar = cleaned.charAt(i);
                    break;
                }
            }

            if (valueStart == -1) return "El agente IA seleccionó el estilo más adecuado.";

            int valueEnd = cleaned.indexOf(quoteChar, valueStart);
            if (valueEnd == -1) return "El agente IA seleccionó el estilo más adecuado.";

            return cleaned.substring(valueStart, valueEnd).trim();
        } catch (Exception e) {
            return "El agente IA seleccionó el estilo más adecuado basándose en tus requisitos.";
        }
    }

    /**
     * Construye el JSON de respuesta con todos los muebles creados.
     */
    private String construirRespuestaJSON(FurnitureFactory factory, Silla silla, Mesa mesa, Lampara lampara,
                                           String razonIA, String tipoEspacio, String presupuesto, String ambiente) {

        return "{"
                + "\"success\": true,"
                + "\"estilo\": \"" + escapeJSON(factory.getEstilo()) + "\","
                + "\"razonIA\": \"" + escapeJSON(razonIA) + "\","
                + "\"requisitos\": {"
                + "  \"tipoEspacio\": \"" + escapeJSON(tipoEspacio) + "\","
                + "  \"presupuesto\": \"" + escapeJSON(presupuesto) + "\","
                + "  \"ambiente\": \"" + escapeJSON(ambiente) + "\""
                + "},"
                + "\"muebles\": {"
                + "  \"silla\": {"
                + "    \"nombre\": \"" + escapeJSON(silla.getName()) + "\","
                + "    \"estilo\": \"" + escapeJSON(silla.getStyle()) + "\","
                + "    \"material\": \"" + escapeJSON(silla.getMaterial()) + "\","
                + "    \"descripcion\": \"" + escapeJSON(silla.getDescription()) + "\","
                + "    \"color\": \"" + escapeJSON(silla.getColor()) + "\","
                + "    \"precio\": " + silla.getPrice()
                + "  },"
                + "  \"mesa\": {"
                + "    \"nombre\": \"" + escapeJSON(mesa.getName()) + "\","
                + "    \"estilo\": \"" + escapeJSON(mesa.getStyle()) + "\","
                + "    \"material\": \"" + escapeJSON(mesa.getMaterial()) + "\","
                + "    \"descripcion\": \"" + escapeJSON(mesa.getDescription()) + "\","
                + "    \"color\": \"" + escapeJSON(mesa.getColor()) + "\","
                + "    \"precio\": " + mesa.getPrice()
                + "  },"
                + "  \"lampara\": {"
                + "    \"nombre\": \"" + escapeJSON(lampara.getName()) + "\","
                + "    \"estilo\": \"" + escapeJSON(lampara.getStyle()) + "\","
                + "    \"material\": \"" + escapeJSON(lampara.getMaterial()) + "\","
                + "    \"descripcion\": \"" + escapeJSON(lampara.getDescription()) + "\","
                + "    \"color\": \"" + escapeJSON(lampara.getColor()) + "\","
                + "    \"precio\": " + lampara.getPrice()
                + "  }"
                + "},"
                + "\"precioTotal\": " + (silla.getPrice() + mesa.getPrice() + lampara.getPrice())
                + "}";
    }

    /**
     * Versión raw de consultarIA que devuelve el contenido completo de la IA
     * para poder extraer la razón.
     */
    private String consultarIA_raw(String tipoEspacio, String presupuesto, String ambiente, String key) throws Exception {
        String systemPrompt = "Eres un experto diseñador de interiores. Tu trabajo es analizar los requisitos "
                + "del cliente y decidir cuál estilo de muebles es el más adecuado. "
                + "Los estilos disponibles son EXACTAMENTE estos tres: Moderno, Rustico, Industrial. "
                + "REGLAS ESTRICTAS: "
                + "1. Debes responder con un JSON válido y NADA más. "
                + "2. El JSON debe tener exactamente dos campos: 'estilo' y 'razon'. "
                + "3. El campo 'estilo' SOLO puede ser: 'Moderno', 'Rustico' o 'Industrial'. "
                + "4. El campo 'razon' debe explicar en 2-3 oraciones por qué elegiste ese estilo. "
                + "5. NO incluyas markdown, NO incluyas ```json, SOLO el JSON puro.";

        String userPrompt = "Necesito muebles para mi espacio. Estos son mis requisitos: "
                + "- Tipo de espacio: " + tipoEspacio + " "
                + "- Presupuesto: " + presupuesto + " "
                + "- Ambiente deseado: " + ambiente + " "
                + "Analiza mis requisitos y decide cuál estilo de muebles es el mejor para mí.";

        systemPrompt = escapeJSON(systemPrompt);
        userPrompt = escapeJSON(userPrompt);

        String requestBody = "{"
                + "\"model\": \"" + MODEL + "\","
                + "\"messages\": ["
                + "  {\"role\": \"system\", \"content\": \"" + systemPrompt + "\"},"
                + "  {\"role\": \"user\", \"content\": \"" + userPrompt + "\"}"
                + "],"
                + "\"temperature\": 0.3,"
                + "\"max_tokens\": 300"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GROQ_API_URL))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + response.body());
        }

        return extraerContenido(response.body());
    }

    /**
     * Motor de inferencia heurística para cuando no hay conexión a Groq API o no hay API Key.
     * Evalúa las características espaciales, presupuestarias y estéticas.
     */
    private String inferirEstiloHeuristico(String tipoEspacio, String presupuesto, String ambiente) {
        String espacio = (tipoEspacio != null) ? tipoEspacio.toLowerCase() : "";
        String amb = (ambiente != null) ? ambiente.toLowerCase() : "";

        // Reglas de decisión heurística basadas en diseño de interiores:
        if (amb.contains("cálido") || amb.contains("acogedor") || amb.contains("natural") || amb.contains("orgánico")
                || espacio.contains("terraza") || espacio.contains("comedor")) {
            return "Rústico";
        } else if (amb.contains("urbano") || amb.contains("audaz") || amb.contains("vintage") || amb.contains("carácter")
                || espacio.contains("loft") || espacio.contains("estudio creativo") || espacio.contains("cafetería")) {
            return "Industrial";
        } else {
            // Moderno para minimalista, elegante, profesional, dormitorio, oficina, o alto presupuesto
            return "Moderno";
        }
    }

    /**
     * Genera una explicación contextualizada para la selección del estilo.
     */
    private String generarRazonHeuristica(String estilo, String tipoEspacio, String presupuesto, String ambiente) {
        switch (estilo) {
            case "Rústico":
                return "Para un espacio como '" + tipoEspacio + "' con ambiente '" + ambiente + "', la calidez de la madera maciza de roble y los detalles artesanales aportan la naturalidad y confort ideales para la estancia.";
            case "Industrial":
                return "Dado que buscas un ambiente '" + ambiente + "' en un entorno de '" + tipoEspacio + "', el estilo Industrial con estructuras de hierro forjado y hormigón pulido ofrece el balance perfecto de carácter, durabilidad y autenticidad urbana.";
            case "Moderno":
            default:
                return "Para optimizar un espacio de tipo '" + tipoEspacio + "' buscando una atmósfera '" + ambiente + "', las líneas limpias, el acero pulido y las superficies de vidrio templado maximizan la luminosidad y sofisticación.";
        }
    }

    /**
     * Construye un JSON de error.
     */
    private String construirErrorJSON(String mensaje) {
        return "{"
                + "\"success\": false,"
                + "\"error\": \"" + escapeJSON(mensaje) + "\""
                + "}";
    }

    /**
     * Escapa caracteres especiales para JSON.
     */
    private String escapeJSON(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}
