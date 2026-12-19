
package com.svfshield.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.svfshield.dao.DashboardDAO;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Dashboard implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        DashboardDAO dao = new DashboardDAO();

        try {
            int total = dao.getTotalLogs();
            int success = dao.getSuccessfulLogins();
            int failed = dao.getFailedLogins();

            List<Map<String, String>> recent =
                    dao.getRecentLogs();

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
                        .append(escape(log.get("username"))).append("\",");
                json.append("\"eventType\":\"")
                        .append(escape(log.get("eventType"))).append("\",");
                json.append("\"ipAddress\":\"")
                        .append(escape(log.get("ipAddress"))).append("\",");
                json.append("\"status\":\"")
                        .append(escape(log.get("status"))).append("\",");
                json.append("\"time\":\"")
                        .append(escape(log.get("time"))).append("\"");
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
                        .append(escape(event.get("eventType"))).append("\",");
                json.append("\"count\":")
                        .append(event.get("count"));
                json.append("}");
            }

            json.append("]");
            json.append("}");

            byte[] response =
                    json.toString().getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }

        } catch (Exception e) {

            e.printStackTrace();

            String error = "{\"error\":\"Dashboard data unavailable\"}";
            byte[] response = error.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(500, response.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        }
    }

    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public void showDashboard(Scanner sc) {
    }
}
