package com.mrp;

import com.mrp.http.handlers.UsersHandler;
import com.sun.net.httpserver.HttpServer;
import com.mrp.http.handlers.LeaderboardHandler;
import com.mrp.http.handlers.RecommendationHandler;

import java.io.IOException;
import java.net.InetSocketAddress;

public class MRPServer {
    public static void main(String[] args) {
        try {
            int port = getPort();
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

            // Wire adapters (option B)
            server.createContext("/api/leaderboard", new LeaderboardHandler.Index());
            server.createContext("/api/recommendations", new RecommendationHandler.Index());
            server.createContext("/api/users/register", new UsersHandler.Register());
            server.createContext("/api/users/login",    new UsersHandler.Login());
            server.createContext("/api/users",          new UsersHandler.Profile());
            server.createContext("/health", ex -> {
                byte[] ok = "{\"status\":\"ok\"}".getBytes();
                ex.getResponseHeaders().add("Content-Type", "application/json");
                ex.sendResponseHeaders(200, ok.length);
                try (var os = ex.getResponseBody()) { os.write(ok); }
            });

            server.setExecutor(null);
            server.start();
            System.out.println("MRP server running on http://localhost:" + port);

        } catch (Throwable t) {
            // Ensures you SEE the real cause if startup fails
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static int getPort() {
        String p = System.getenv("PORT");
        try { return p == null ? 8080 : Integer.parseInt(p); }
        catch (NumberFormatException e) { return 8080; }
    }
}
