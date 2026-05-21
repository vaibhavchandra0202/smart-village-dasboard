package com.smartvillage;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.stream.Collectors;

// ════════════════════════════════════════════════════════════
//  KPI Handler   GET /api/kpi
// ════════════════════════════════════════════════════════════
class KpiHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (VillageServer.handleOptions(ex)) return;
        try {
            String sql = "SELECT * FROM kpi_snapshot ORDER BY snapshot_date DESC LIMIT 1";
            String json = "{\"population\":3842,\"water_coverage\":87,\"electrification\":94,\"open_grievances\":12}";
            try (Connection conn = DatabaseManager.getConnection();
                 Statement  stmt = conn.createStatement();
                 ResultSet  rs   = stmt.executeQuery(sql)) {
                if (rs.next()) {
                    json = String.format(
                        "{\"population\":%d,\"water_coverage\":%.1f,\"electrification\":%.1f,\"open_grievances\":%d}",
                        rs.getInt("population"),
                        rs.getDouble("water_coverage"),
                        rs.getDouble("electrification"),
                        rs.getInt("open_grievances")
                    );
                }
            }
            VillageServer.sendJson(ex, 200, json);
        } catch (Exception e) {
            VillageServer.sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}

// ════════════════════════════════════════════════════════════
//  Grievance Handler  GET/POST  /api/grievances
// ════════════════════════════════════════════════════════════
class GrievanceHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (VillageServer.handleOptions(ex)) return;
        String method = ex.getRequestMethod();
        try {
            if ("GET".equalsIgnoreCase(method))       handleGet(ex);
            else if ("POST".equalsIgnoreCase(method)) handlePost(ex);
            else VillageServer.sendJson(ex, 405, "{\"error\":\"Method not allowed\"}");
        } catch (Exception e) {
            VillageServer.sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private void handleGet(HttpExchange ex) throws IOException, SQLException {
        String sql = "SELECT g.*, c.name AS citizen_name FROM grievances g " +
                     "LEFT JOIN citizens c ON g.citizen_id = c.id " +
                     "ORDER BY g.created_at DESC";
        StringBuilder json = new StringBuilder("[");
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                json.append(String.format(
                    "{\"id\":%d,\"citizen_id\":\"%s\",\"citizen_name\":\"%s\",\"title\":\"%s\",\"category\":\"%s\",\"priority\":\"%s\",\"status\":\"%s\",\"created_at\":\"%s\"}",
                    rs.getInt("id"), rs.getString("citizen_id"),
                    rs.getString("citizen_name") != null ? rs.getString("citizen_name") : "Unknown",
                    rs.getString("title"), rs.getString("category"),
                    rs.getString("priority"), rs.getString("status"),
                    rs.getTimestamp("created_at")
                ));
                first = false;
            }
        }
        json.append("]");
        VillageServer.sendJson(ex, 200, json.toString());
    }

    private void handlePost(HttpExchange ex) throws IOException, SQLException {
        String body = new BufferedReader(new InputStreamReader(ex.getRequestBody()))
            .lines().collect(Collectors.joining());
        String sql = "INSERT INTO grievances (citizen_id,title,category,priority,status) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, extract(body,"citizen_id"));
            ps.setString(2, extract(body,"title"));
            ps.setString(3, extract(body,"category") != null ? extract(body,"category") : "General");
            ps.setString(4, extract(body,"priority")  != null ? extract(body,"priority")  : "medium");
            ps.setString(5, "open");
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            VillageServer.sendJson(ex, 201, "{\"message\":\"Grievance filed\",\"id\":" + keys.getInt(1) + "}");
        }
    }

    private String extract(String json, String key) {
        String p = "\"" + key + "\"";
        int idx = json.indexOf(p); if (idx < 0) return null;
        int c = json.indexOf(':', idx + p.length());
        int q1 = json.indexOf('"', c + 1);
        int q2 = json.indexOf('"', q1 + 1);
        return json.substring(q1 + 1, q2);
    }
}

// ════════════════════════════════════════════════════════════
//  Scheme Handler  GET /api/schemes
// ════════════════════════════════════════════════════════════
class SchemeHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange ex) throws IOException {
        if (VillageServer.handleOptions(ex)) return;
        try {
            StringBuilder json = new StringBuilder("[");
            String sql = "SELECT * FROM schemes";
            try (Connection conn = DatabaseManager.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs   = stmt.executeQuery(sql)) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    json.append(String.format(
                        "{\"id\":%d,\"name\":\"%s\",\"beneficiaries\":%d,\"target\":%d,\"budget_lakhs\":%.2f,\"status\":\"%s\"}",
                        rs.getInt("id"), rs.getString("name"),
                        rs.getInt("beneficiaries"), rs.getInt("target"),
                        rs.getDouble("budget_lakhs"), rs.getString("status")
                    ));
                    first = false;
                }
            }
            json.append("]");
            VillageServer.sendJson(ex, 200, json.toString());
        } catch (Exception e) {
            VillageServer.sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}

// ════════════════════════════════════════════════════════════
//  Static File Handler — serves frontend/index.html etc.
// ════════════════════════════════════════════════════════════
class StaticHandler implements HttpHandler {
    private final String rootDir;
    StaticHandler(String rootDir) { this.rootDir = rootDir; }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if ("/".equals(path) || path.isEmpty()) path = "/index.html";

        File file = new File(rootDir + path);
        if (!file.exists() || file.isDirectory()) {
            String body = "404 Not Found";
            ex.sendResponseHeaders(404, body.length());
            ex.getResponseBody().write(body.getBytes());
            ex.getResponseBody().close();
            return;
        }

        String contentType = "text/html";
        if (path.endsWith(".css"))  contentType = "text/css";
        if (path.endsWith(".js"))   contentType = "application/javascript";
        if (path.endsWith(".png"))  contentType = "image/png";
        if (path.endsWith(".ico"))  contentType = "image/x-icon";

        ex.getResponseHeaders().set("Content-Type", contentType);
        byte[] bytes = Files.readAllBytes(file.toPath());
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}
