package com.mrp.service;

import com.mrp.dao.UserDAO;
import com.mrp.util.Passwords;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {
    private static final Map<String, String> tokens = new ConcurrentHashMap<>();

    public static class AuthFailed extends Exception { public AuthFailed(String m){super(m);} }

    public static String login(String username, String password) throws Exception {
        var opt = UserDAO.findByUsername(username);
        if (opt.isEmpty()) throw new AuthFailed("invalid credentials");
        var u = opt.get();
        if (!u.password.equals(Passwords.hash(password))) throw new AuthFailed("invalid credentials");
        String token = username + "-mrpToken";
        tokens.put(token, username);
        return token;
    }

    public static String requireAuthUser(HttpExchange ex) {
        try {
            var h = ex.getRequestHeaders().getFirst("Authorization");
            if (h == null || !h.startsWith("Bearer ")) {
                ex.sendResponseHeaders(401, -1);
                return null;
            }
            String token = h.substring(7).trim();
            String user = tokens.get(token);
            if (user == null) {
                ex.sendResponseHeaders(401, -1);
                return null;
            }
            return user;
        } catch (Exception e) {
            try { ex.sendResponseHeaders(401, -1); } catch (Exception ignored) {}
            return null;
        }
    }
}