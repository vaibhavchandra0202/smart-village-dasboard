package com.smartvillage;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;


public class VillageServer {

    public static void main(String[] args) throws IOException {
        // Initialize DB
        DatabaseManager.init();

        // Create HTTP server on port 7070
        HttpServer server = HttpServer.create(new InetSocketAddress(7070), 0);

        // Register endpoints
        server.createContext("/api/citizens",       new CitizenHandler());
        server.createContext("/api/kpi",            new KpiHandler());
        server.createContext("/api/grievances",     new GrievanceHandler());
        server.createContext("/api/schemes",        new SchemeHandler());

        // Serve frontend static files
        server.createContext("/", new StaticHandler("frontend"));

        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  Smart Village Dashboard Server      ║");
        System.out.println("║  http://localhost:7070               ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    /** Adds CORS headers so browser frontend can call the API */
    static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin",  "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
    }

    static void sendJson(HttpExchange exchange, int code, String json) throws IOException {
        addCorsHeaders(exchange);
        byte[] bytes = json.getBytes("UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
    }

    /** Handle preflight OPTIONS requests */
    static boolean handleOptions(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            addCorsHeaders(exchange);
            exchange.sendResponseHeaders(204, -1);
            return true;
        }
        return false;
    }
}
