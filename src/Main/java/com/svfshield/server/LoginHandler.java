
package com.svfshield.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.svfshield.dao.UserDAO;
import com.svfshield.model.User;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class LoginHandler implements HttpHandler {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        String username = "";
        String password = "";

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                String key = URLDecoder.decode(
                        parts[0], StandardCharsets.UTF_8);

                String value = URLDecoder.decode(
                        parts[1], StandardCharsets.UTF_8);

                if (key.equals("username")) username = value;
                if (key.equals("password")) password = value;
            }
        }

        User user = userDAO.login(username, password);

        if (user != null) {

            exchange.getResponseHeaders().set(
                    "Location", "/dashboard.html");

            exchange.sendResponseHeaders(303, -1);
            exchange.close();

        } else {

            String message =
                    "<html><body>" +
                            "<h1>Invalid Username or Password!</h1>" +
                            "<a href='/index.html'>Try Again</a>" +
                            "</body></html>";

            byte[] response = message.getBytes(
                    StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/html; charset=UTF-8");

            exchange.sendResponseHeaders(401, response.length);

            try (var os = exchange.getResponseBody()) {
                os.write(response);
            }
        }
    }
}
