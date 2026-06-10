package main.java.server;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import main.java.controller.GradeTrackerController;
import main.java.model.Student;
import main.java.util.JsonHelper;

/**
 * HTTP layer: maps URLs to GradeTrackerController (MVC).
 * Serves static files from /web and JSON API under /api/*
 */
public class WebServer {

    private static final int PORT = 8082;
    private final GradeTrackerController controller;
    private final Path webRoot;

    public WebServer(GradeTrackerController controller, Path webRoot) {
        this.controller = controller;
        this.webRoot = webRoot;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/students", this::handleStudents);
        server.createContext("/api/stats", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            sendJson(exchange, 200, JsonHelper.mapToJson(controller.getDashboardStats()));
        });
        server.createContext("/api/report", exchange -> {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            sendJson(exchange, 200, JsonHelper.mapToJson(controller.getReport()));
        });
        server.createContext("/", this::handleStatic);

        server.setExecutor(null);
        server.start();
        System.out.println("Student Grade Tracker running at http://localhost:" + PORT);
        System.out.println("Open the URL in your browser. API: /api/students, /api/stats, /api/report");
    }

    private void handleStudents(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        try {
            switch (method.toUpperCase()) {
                case "GET" -> {
                    ArrayList<Student> list = controller.getAllStudents();
                    String json = JsonHelper.studentsToJson(list, GradeTrackerController.PASSING_GRADE);
                    sendJson(exchange, 200, json);
                }
                case "POST" -> handleAddStudent(exchange);
                case "PUT" -> handleUpdateStudent(exchange);
                case "DELETE" -> handleDeleteStudent(exchange);
                default -> sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        } catch (IllegalArgumentException ex) {
            sendJson(exchange, 400, "{\"error\":\"" + JsonHelper.escape(ex.getMessage()) + "\"}");
        }
    }

    private void handleAddStudent(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String studentId = JsonHelper.extractString(body, "studentId");
        String name = JsonHelper.extractString(body, "name");
        int grade = JsonHelper.extractInt(body, "grade");

        Student created = controller.addStudent(studentId, name, grade);
        String status = controller.getPassStatus(created.getGrade());
        sendJson(exchange, 201, JsonHelper.studentToJson(created, status));
    }

    private void handleUpdateStudent(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String studentId = JsonHelper.extractString(body, "studentId");
        String name = JsonHelper.extractString(body, "name");
        int grade = JsonHelper.extractInt(body, "grade");

        Student updated = controller.updateStudent(studentId, name, grade);
        String status = controller.getPassStatus(updated.getGrade());
        sendJson(exchange, 200, JsonHelper.studentToJson(updated, status));
    }

    private void handleDeleteStudent(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String studentId = null;
        if (query != null && query.startsWith("id=")) {
            studentId = query.substring(3);
        }
        if (studentId == null || studentId.isEmpty()) {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            studentId = JsonHelper.extractString(body, "studentId");
        }
        controller.deleteStudent(studentId);
        sendJson(exchange, 200, "{\"success\":true}");
    }

    private void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) {
            path = "/index.html";
        }

        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!file.startsWith(webRoot) || !Files.exists(file) || Files.isDirectory(file)) {
            sendText(exchange, 404, "Not Found");
            return;
        }

        String contentType = contentTypeFor(file.toString());
        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String contentTypeFor(String filename) {
        if (filename.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (filename.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (filename.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static Path resolveWebRoot() {
        Path cwd = Paths.get("").toAbsolutePath();
        Path optionA = cwd.resolve("web");
        Path optionB = cwd.resolve("src").resolve("main").resolve("web");
        if (Files.isDirectory(optionA)) {
            return optionA;
        }
        if (Files.isDirectory(optionB)) {
            return optionB;
        }
        return optionA;
    }
}
