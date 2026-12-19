package com.svfshield.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.svfshield.dao.DashboardDAO;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class WebServer {

    private static final String WEB_FOLDER =
            "C:\\Users\\khhus\\workspace_java\\SVFShield\\src\\webapp";

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/login", new LoginHandler());

        server.createContext("/dashboard-data", new DashboardDataHandler());

        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("SVFShield server started at http://localhost:8080");
    }

    static class DashboardDataHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            DashboardDAO dao = new DashboardDAO();

            try {
                int total = dao.getTotalLogs();
                int success = dao.getSuccessfulLogins();
                int failed = dao.getFailedLogins();

                List<Map<String, String>> recent = dao.getRecentLogs();
                List<Map<String, String>> eventStats =
                        dao.getEventTypeCounts();

                StringBuilder json = new StringBuilder();

                json.append("{");
                json.append("\"total\":").append(total).append(",");
                json.append("\"success\":").append(success).append(",");
                json.append("\"failed\":").append(failed).append(",");

                json.append("\"recent\":[");

                for (int i = 0; i < recent.size(); i++) {
                    Map<String, String> log = recent.get(i);

                    if (i > 0) {
                        json.append(",");
                    }

                    json.append("{");
                    json.append("\"username\":\"")
                            .append(escapeJson(log.get("username"))).append("\",");
                    json.append("\"eventType\":\"")
                            .append(escapeJson(log.get("eventType"))).append("\",");
                    json.append("\"ipAddress\":\"")
                            .append(escapeJson(log.get("ipAddress"))).append("\",");
                    json.append("\"status\":\"")
                            .append(escapeJson(log.get("status"))).append("\",");
                    json.append("\"time\":\"")
                            .append(escapeJson(log.get("time"))).append("\"");
                    json.append("}");
                }

                json.append("],");

                json.append("\"eventStats\":[");

                for (int i = 0; i < eventStats.size(); i++) {
                    Map<String, String> event = eventStats.get(i);

                    if (i > 0) {
                        json.append(",");
                    }

                    json.append("{");
                    json.append("\"eventType\":\"")
                            .append(escapeJson(event.get("eventType"))).append("\",");
                    json.append("\"count\":")
                            .append(event.get("count"));
                    json.append("}");
                }

                json.append("]");
                json.append("}");

                sendResponse(
                        exchange,
                        200,
                        json.toString(),
                        "application/json; charset=UTF-8"
                );

            } catch (Exception e) {
                e.printStackTrace();

                sendResponse(
                        exchange,
                        500,
                        "{\"error\":\"Database error\"}",
                        "application/json; charset=UTF-8"
                );
            }
        }
    }

    static class StaticFileHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            Path root = Paths.get(WEB_FOLDER).toAbsolutePath().normalize();
            Path file = root.resolve(requestPath.substring(1))
                    .normalize();

            if (!file.startsWith(root)) {
                sendResponse(
                        exchange, 403, "Forbidden", "text/plain; charset=UTF-8"
                );
                return;
            }

            if (!Files.exists(file) || Files.isDirectory(file)) {
                sendResponse(
                        exchange, 404, "File not found", "text/plain; charset=UTF-8"
                );
                return;
            }

            String contentType = "text/plain; charset=UTF-8";
            String name = file.getFileName().toString().toLowerCase();

            if (name.endsWith(".html")) {
                contentType = "text/html; charset=UTF-8";
            } else if (name.endsWith(".css")) {
                contentType = "text/css; charset=UTF-8";
            } else if (name.endsWith(".js")) {
                contentType = "application/javascript; charset=UTF-8";
            } else if (name.endsWith(".png")) {
                contentType = "image/png";
            } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
                contentType = "image/jpeg";
            }

            byte[] data = Files.readAllBytes(file);

            exchange.getResponseHeaders().set(
                    "Content-Type", contentType
            );

            exchange.sendResponseHeaders(200, data.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }
        }
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void sendResponse(
            HttpExchange exchange,
            int status,
            String response,
            String contentType
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, data.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(data);
        }
    }
}