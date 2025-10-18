package com.mrp.http.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal users/auth handler with in-memory storage and adapter HttpHandlers.
 * Endpoints:
 *  - POST  /api/users/register                { "username": "...", "password": "..." }
 *  - POST  /api/users/login                   { "username": "...", "password": "..." } -> { "token": "..." }
 *  - GET   /api/users/{username}/profile      Authorization: Bearer <token>
 *
 * Notes:
 * - In-memory USERS/TOKENS for demo. Replace with your repo/service later.
 * - Very small JSON helper to avoid adding dependencies.
 */
public class UsersHandler {

    // --- In-memory demo store ---
    private static final Map<String, String> USERS  = new ConcurrentHashMap<>(); // username -> password (plain for demo)
    private static final Map<String, String> TOKENS = new ConcurrentHashMap<>(); // token -> username

    // --- Public logic methods (called by adapters) ---

    /** POST /api/users/register — body: {"username":"...","password":"..."} */
    public void handleRegister(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"method_not_allowed\"}");
            return;
        }
        String body = readBody(ex);
        String username = json(body, "username");
        String password = json(body, "password");
        if (isBlank(username) || isBlank(password)) {
            send(ex, 400, "{\"error\":\"username and password required\"}");
            return;
        }
        if (USERS.putIfAbsent(username, password) != null) {
            send(ex, 409, "{\"error\":\"username_taken\"}");
            return;
        }
        send(ex, 201, "{\"status\":\"registered\"}");
    }

    /** POST /api/users/login — body: {"username":"...","password":"..."} -> {"token":"..."} */
    public void handleLogin(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"method_not_allowed\"}");
            return;
        }
        String body = readBody(ex);
        String username = json(body, "username");
        String password = json(body, "password");
        if (isBlank(username) || isBlank(password)) {
            send(ex, 400, "{\"error\":\"username and password required\"}");
            return;
        }
        String stored = USERS.get(username);
        if (stored == null || !stored.equals(password)) {
            send(ex, 401, "{\"error\":\"invalid_credentials\"}");
            return;
        }
        String token = username + "-" + UUID.randomUUID();
        TOKENS.put(token, username);
        send(ex, 200, "{\"token\":\"" + token + "\"}");
    }

    /** GET /api/users/{username}/profile — header: Authorization: Bearer <token> */
    public void handleProfile(HttpExchange ex, String path) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            send(ex, 405, "{\"error\":\"method_not_allowed\"}");
            return;
        }
        // match /api/users/{u}/profile
        Pattern p = Pattern.compile("^/api/users/([^/]+)/profile$");
        Matcher m = p.matcher(path);
        if (!m.matches()) {
            send(ex, 404, "{\"error\":\"not_found\"}");
            return;
        }
        String username = m.group(1);

        // auth
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            send(ex, 401, "{\"error\":\"missing bearer token\"}");
            return;
        }
        String token = auth.substring("Bearer ".length()).trim();
        String tokenUser = TOKENS.get(token);
        if (tokenUser == null) {
            send(ex, 401, "{\"error\":\"invalid token\"}");
            return;
        }
        if (!tokenUser.equals(username)) {
            send(ex, 403, "{\"error\":\"forbidden\"}");
            return;
        }

        // demo profile payload
        String json = """
            {
              "username":"%s",
              "totalRatings":0,
              "averageScore":0.0,
              "favoriteGenre":"unknown"
            }
            """.formatted(username).replace("\n", "");
        send(ex, 200, json);
    }

    // --- Adapters (Option B): plug these into HttpServer.createContext(...) ---

    /** POST /api/users/register */
    public static class Register implements HttpHandler {
        private final UsersHandler delegate = new UsersHandler();
        @Override public void handle(HttpExchange ex) throws IOException {
            try { delegate.handleRegister(ex); }
            catch (Throwable t) { t.printStackTrace(); serverError(ex); }
        }
    }

    /** POST /api/users/login */
    public static class Login implements HttpHandler {
        private final UsersHandler delegate = new UsersHandler();
        @Override public void handle(HttpExchange ex) throws IOException {
            try { delegate.handleLogin(ex); }
            catch (Throwable t) { t.printStackTrace(); serverError(ex); }
        }
    }

    /**
     * Prefix context adapter for all /api/users/... routes where we need to parse the remainder.
     * You must register this with createContext("/api/users", new UsersHandler.Profile()).
     */
    public static class Profile implements HttpHandler {
        private final UsersHandler delegate = new UsersHandler();
        @Override public void handle(HttpExchange ex) throws IOException {
            try { delegate.handleProfile(ex, ex.getRequestURI().getPath()); }
            catch (Throwable t) { t.printStackTrace(); serverError(ex); }
        }
    }

    // --- Minimal helpers ---

    private static String readBody(HttpExchange ex) throws IOException {
        byte[] bytes = ex.getRequestBody().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // super-minimal JSON reader for {"key":"value"} (ok for this demo)
    private static String json(String body, String key) {
        String pat = "\"" + key + "\"";
        int i = body.indexOf(pat);
        if (i < 0) return null;
        int colon = body.indexOf(':', i + pat.length());
        if (colon < 0) return null;
        int q1 = body.indexOf('"', colon + 1);
        int q2 = body.indexOf('"', q1 + 1);
        if (q1 < 0 || q2 < 0) return null;
        return body.substring(q1 + 1, q2);
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private static void send(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static void serverError(HttpExchange ex) throws IOException {
        send(ex, 500, "{\"error\":\"server_error\"}");
    }
}
