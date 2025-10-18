package com.mrp.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class LeaderboardHandler {

    // Your existing logic
    public void handleRequest(HttpExchange ex) throws IOException {
        // TODO your logic here (make sure to set headers + sendResponseHeaders + write body)
        // Example minimal success body (you can remove after debugging):
        byte[] body = "{\"leaderboard\":[]}".getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(200, body.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(body); }
    }

    /** Adapter */
    public static class Index implements HttpHandler {
        private final LeaderboardHandler delegate = new LeaderboardHandler();

        @Override public void handle(HttpExchange ex) throws IOException {
            try {
                delegate.handleRequest(ex);
            } catch (Throwable t) {
                t.printStackTrace(); // make the cause visible in the console
                byte[] body = ("{\"error\":\""+ t.getClass().getSimpleName() +"\"}")
                        .getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().add("Content-Type", "application/json");
                try { ex.sendResponseHeaders(500, body.length); } catch (IllegalStateException ignored) {}
                try (OutputStream os = ex.getResponseBody()) { os.write(body); }
            }
        }
    }
}
