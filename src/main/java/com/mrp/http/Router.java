package com.mrp.http;

import com.mrp.http.handlers.*;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class Router {
    private final HttpServer server;

    public Router(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(16));

        server.createContext("/api/users/register", new UsersHandler.Register());
        server.createContext("/api/users/login", new UsersHandler.Login());
        server.createContext("/api/users", new UsersHandler.Profile());
        server.createContext("/api/media", new MediaHandler.Index());
        server.createContext("/api/ratings", new RatingsHandler.Index());
        server.createContext("/api/leaderboard", new LeaderboardHandler.Index());
        server.createContext("/api/recommendations", new RecommendationHandler.Index());
    }

    public void start() { server.start(); }
}