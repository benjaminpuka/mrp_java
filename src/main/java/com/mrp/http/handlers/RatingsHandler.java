package com.mrp.http.handlers;

import com.mrp.service.AuthService;
import com.mrp.service.RatingService;
import com.mrp.util.JSON;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.net.URI;
import java.util.Map;

public class RatingsHandler {
    public static class Index implements HttpHandler {
        @Override public void handle(HttpExchange ex) {
            try {
                URI uri = ex.getRequestURI();
                String[] parts = uri.getPath().split("/");
                if (parts.length < 4) { ex.sendResponseHeaders(404, -1); return; }
                int ratingId = Integer.parseInt(parts[3]);
                String action = parts.length >=5 ? parts[4] : "";

                String user = AuthService.requireAuthUser(ex); if (user == null) return;

                if ("PUT".equalsIgnoreCase(ex.getRequestMethod())) {
                    RatingService.update(user, ratingId, JSON.MAPPER.readTree(ex.getRequestBody()));
                    Responses.json(ex, 200, Map.of("message", "updated"));
                } else if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
                    RatingService.delete(user, ratingId);
                    Responses.json(ex, 200, Map.of("message", "deleted"));
                } else if ("POST".equalsIgnoreCase(ex.getRequestMethod()) && "like".equals(action)) {
                    RatingService.like(user, ratingId);
                    Responses.json(ex, 200, Map.of("message", "liked"));
                } else {
                    ex.sendResponseHeaders(405, -1);
                }
            } catch (Exception e) { Responses.error(ex); }
        }
    }

    public static void handleMediaRatings(HttpExchange ex, int mediaId) {
        try {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String user = AuthService.requireAuthUser(ex); if (user == null) return;
                var node = JSON.MAPPER.readTree(ex.getRequestBody());
                int id = RatingService.create(user, mediaId, node);
                Responses.json(ex, 201, Map.of("id", id));
            } else if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                Responses.json(ex, 200, RatingService.listForMedia(mediaId));
            } else {
                ex.sendResponseHeaders(405, -1);
            }
        } catch (Exception e) { Responses.error(ex); }
    }
}