package com.tracker;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.Map;

/** Starts the web server (built into Java) and connects web requests to the DAO. */
public class Main {
    private static final StudentDAO dao = new StudentDAO();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/api/students", Main::api);
        server.createContext("/", Main::page);
        server.start();
        System.out.println("Open http://localhost:8080");
    }

    /** GET = report, POST = add or update, DELETE = delete. */
    private static void api(HttpExchange ex) throws IOException {
        try {
            String method = ex.getRequestMethod();
            // Only our own page sends this header, so other websites cannot change data
            if (!method.equals("GET") && ex.getRequestHeaders().getFirst("X-App") == null) {
                send(ex, 403, "application/json", "{\"error\":\"Not allowed\"}");
                return;
            }
            if (method.equals("POST")) {
                dao.save(read(ex));
            } else if (method.equals("DELETE")) {
                dao.delete(Integer.parseInt(ex.getRequestURI().getQuery().replace("id=", "")));
            }
            send(ex, 200, "application/json", GradeService.report(dao.findAll()));
        } catch (IllegalArgumentException e) {
            error(ex, 400, e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            error(ex, 400, "This roll number already has marks for that subject.");
        } catch (SQLException e) {
            e.printStackTrace();
            error(ex, 500, "Database error. Check MySQL and DBConnection.java.");
        }
    }

    /** Reads the form data and validates it. */
    private static Student read(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] p = pair.split("=", 2);
            if (p.length == 2) form.put(p[0], URLDecoder.decode(p[1], StandardCharsets.UTF_8).trim());
        }
        String name = text(form, "name", 100);
        String roll = text(form, "rollNo", 30);
        String subject = text(form, "subject", 100);
        double marks = Double.parseDouble(text(form, "marks", 10));
        if (!(marks >= 0 && marks <= 100)) {
            throw new IllegalArgumentException("Marks must be between 0 and 100.");
        }
        return new Student(Integer.parseInt(form.getOrDefault("id", "0")), name, roll, subject, marks);
    }

    private static String text(Map<String, String> form, String key, int max) {
        String value = form.getOrDefault(key, "");
        if (value.isEmpty() || value.length() > max) {
            throw new IllegalArgumentException("Please enter a valid " + key + ".");
        }
        return value;
    }

    /** Serves the HTML, CSS and JS files from src/main/resources/web. */
    private static void page(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        String type = path.endsWith(".css") ? "text/css" : path.endsWith(".js") ? "text/javascript" : "text/html";
        boolean known = path.equals("/index.html") || path.equals("/style.css") || path.equals("/app.js");
        try (InputStream in = known ? Main.class.getResourceAsStream("/web" + path) : null) {
            if (in == null) send(ex, 404, "text/plain", "Not found");
            else send(ex, 200, type, new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static void error(HttpExchange ex, int code, String message) throws IOException {
        String safe = message == null ? "Invalid input." : message;
        send(ex, code, "application/json", "{\"error\":" + Student.quote(safe) + "}");
    }

    private static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
