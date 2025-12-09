import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class AviatorApiServer {
    private static final int PORT = Integer.parseInt(
            System.getProperty("PORT", System.getenv().getOrDefault("PORT", "8081"))
    );
    private static final Path INDEX_PATH = Paths.get("public/index.html");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/aviator", new AviatorHandler());
        server.createContext("/", new StaticHandler());
        server.setExecutor(null); // default executor
        server.start();
        System.out.println("Aviator API running on http://localhost:" + PORT + "/aviator");
        System.out.println("Open the game at http://localhost:" + PORT + "/");
    }

    private static final class AviatorHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            double multiplier = AviatorMultiplierGenerator.getAviatorMultiplier();
            String body = "{\"multiplier\":" + String.format(Locale.US, "%.2f", multiplier) + "}";

            byte[] response = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        }
    }

    private static final class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            if ("/".equals(exchange.getRequestURI().getPath())) {
                sendFile(exchange, INDEX_PATH, "text/html; charset=utf-8");
                return;
            }

            exchange.sendResponseHeaders(404, -1);
        }

        private void sendFile(HttpExchange exchange, Path path, String contentType) throws IOException {
            if (!Files.exists(path)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }

            byte[] body = Files.readAllBytes(path);
            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(body);
            }
        }
    }
}
