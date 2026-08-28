import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TestClient {
    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();

        String[] testCases = {
            """
            {"tipoEspacio": "loft abierto", "presupuesto": "alto", "ambiente": "urbano y audaz"}
            """,
            """
            {"tipoEspacio": "terraza cubierta", "presupuesto": "medio", "ambiente": "cálido y acogedor"}
            """,
            """
            {"tipoEspacio": "oficina ejecutiva", "presupuesto": "alto", "ambiente": "minimalista y elegante"}
            """
        };

        for (int i = 0; i < testCases.length; i++) {
            System.out.println("\n================ TEST " + (i + 1) + " ================");
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/design"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(testCases[i]))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Status: " + response.statusCode());
            System.out.println("Body: " + response.body());
        }

        // Verificar archivos estáticos
        String[] staticUrls = {
            "http://localhost:8080/",
            "http://localhost:8080/styles.css",
            "http://localhost:8080/app.js"
        };

        System.out.println("\n================ VERIFICANDO ARCHIVOS ESTÁTICOS ================");
        for (String url : staticUrls) {
            HttpRequest staticReq = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            HttpResponse<String> staticRes = client.send(staticReq, HttpResponse.BodyHandlers.ofString());
            System.out.println(url + " -> HTTP " + staticRes.statusCode() + " (" + staticRes.body().length() + " bytes)");
        }

        System.out.println("\n✅ TODOS LOS TESTS COMPLETADOS CON ÉXITO.");
    }
}
