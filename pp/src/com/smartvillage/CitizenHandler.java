package com.smartvillage;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.sql.*;
import java.util.stream.Collectors;


public class CitizenHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (VillageServer.handleOptions(exchange)) return;

        String method = exchange.getRequestMethod();
        String query  = exchange.getRequestURI().getQuery(); // e.g. ward=Ward+1

        try {
            if ("GET".equalsIgnoreCase(method))  handleGet(exchange, query);
            else if ("POST".equalsIgnoreCase(method)) handlePost(exchange);
            else VillageServer.sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception e) {
            e.printStackTrace();
            VillageServer.sendJson(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }


    private void handleGet(HttpExchange ex, String query) throws IOException, SQLException {
        String wardFilter = null;
        if (query != null && query.startsWith("ward=")) {
            wardFilter = query.substring(5).replace("+", " ");
        }

        String sql = wardFilter == null
            ? "SELECT * FROM citizens ORDER BY last_updated DESC"
            : "SELECT * FROM citizens WHERE ward = ? ORDER BY last_updated DESC";

        StringBuilder json = new StringBuilder("[");
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (wardFilter != null) ps.setString(1, wardFilter);
            ResultSet rs = ps.executeQuery();
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                json.append(citizenToJson(rs));
                first = false;
            }
        }
        json.append("]");
        VillageServer.sendJson(ex, 200, json.toString());
    }

    
    private void handlePost(HttpExchange ex) throws IOException, SQLException {
        String body = new BufferedReader(new InputStreamReader(ex.getRequestBody()))
            .lines().collect(Collectors.joining());

        
        String id      = extractField(body, "id");
        String name    = extractField(body, "name");
        String ward    = extractField(body, "ward");
        String aadhaar = extractField(body, "aadhaar_status");
        String scheme  = extractField(body, "scheme");
        String status  = extractField(body, "status");

        if (id == null || name == null) {
            VillageServer.sendJson(ex, 400, "{\"error\":\"id and name are required\"}");
            return;
        }

        String sql = "INSERT INTO citizens (id,name,ward,aadhaar_status,scheme,last_updated,status) VALUES (?,?,?,?,?,CURDATE(),?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, ward    != null ? ward    : "Ward 1");
            ps.setString(4, aadhaar != null ? aadhaar : "Pending");
            ps.setString(5, scheme  != null ? scheme  : "None");
            ps.setString(6, status  != null ? status  : "active");
            ps.executeUpdate();
        }
        VillageServer.sendJson(ex, 201, "{\"message\":\"Citizen added\",\"id\":\"" + id + "\"}");
    }

    // ─── Helpers ──────────────────────────────────────────────
    private String citizenToJson(ResultSet rs) throws SQLException {
        return String.format(
            "{\"id\":\"%s\",\"name\":\"%s\",\"ward\":\"%s\",\"aadhaar_status\":\"%s\",\"scheme\":\"%s\",\"last_updated\":\"%s\",\"status\":\"%s\"}",
            rs.getString("id"), rs.getString("name"), rs.getString("ward"),
            rs.getString("aadhaar_status"), rs.getString("scheme"),
            rs.getString("last_updated"), rs.getString("status")
        );
    }

    /** Extract a field value from a simple flat JSON string */
    private String extractField(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return null;
        int colon = json.indexOf(':', idx + pattern.length());
        int quote1 = json.indexOf('"', colon + 1);
        int quote2 = json.indexOf('"', quote1 + 1);
        return json.substring(quote1 + 1, quote2);
    }
}
