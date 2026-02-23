package ThreadPool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

/**
 * High-performance HTTP/1.1 server with ThreadPoolExecutor
 * Features:
 * - Concurrent request handling using thread pool
 * - HTTP/1.1 request parsing (GET/POST)
 * - Request routing with pattern matching
 * - Response headers and status codes
 * - Basic authentication support
 * - ReentrantLock for synchronized access to shared resources
 * - Request statistics and metrics
 */
public class Server {
    private final ExecutorService threadPool;
    private final Router router;
    private final AuthManager authManager;
    private long totalRequests = 0;
    private long successfulRequests = 0;
    private long failedRequests = 0;
    private final ReentrantLock statsLock = new ReentrantLock();

    public Server(int poolSize) {
        this.threadPool = Executors.newFixedThreadPool(poolSize);
        this.router = new Router();
        this.authManager = new AuthManager();
        setupRoutes();
        setupAuthUsers();
    }

    private void setupAuthUsers() {
        authManager.addUser("admin", "password123");
        authManager.addUser("user", "user123");
    }

    private void setupRoutes() {
        // Public routes
        router.registerGet("/", (req, res) -> {
            res.setBody("<html><head><title>Web Server</title></head>" +
                    "<body><h1>Welcome to HTTP/1.1 Server</h1>" +
                    "<p>This is a high-performance server using ThreadPoolExecutor</p>" +
                    "<ul><li>GET / - Welcome page</li>" +
                    "<li>GET /api/status - Server status</li>" +
                    "<li>GET /api/stats - Request statistics</li>" +
                    "<li>GET /api/health - Health check</li>" +
                    "<li>POST /api/echo - Echo service (requires auth)</li>" +
                    "</ul></body></html>");
            res.send();
            return null;
        });

        router.registerGet("/api/health", (req, res) -> {
            res.setHeader("Content-Type", "application/json");
            res.setBody("{\"status\":\"healthy\",\"uptime\":\"active\"}");
            res.send();
            return null;
        });

        router.registerGet("/api/stats", (req, res) -> {
            if (!authManager.isUserAuthorized(req, "admin")) {
                HttpResponse.sendUnauthorized(res.writer);
                updateStats(false);
                return null;
            }
            
            statsLock.lock();
            try {
                String stats = String.format(
                        "<html><body><h1>Server Statistics</h1>" +
                        "<table border='1'><tr><td>Total Requests</td><td>%d</td></tr>" +
                        "<tr><td>Successful</td><td>%d</td></tr>" +
                        "<tr><td>Failed</td><td>%d</td></tr></table>" +
                        "</body></html>",
                        totalRequests, successfulRequests, failedRequests);
                res.setBody(stats);
                res.send();
            } finally {
                statsLock.unlock();
            }
            updateStats(true);
            return null;
        });

        router.registerGet("/api/status", (req, res) -> {
            res.setHeader("Content-Type", "application/json");
            res.setBody("{\"status\":\"running\",\"version\":\"1.1\",\"type\":\"ThreadPool-based\"}");
            res.send();
            updateStats(true);
            return null;
        });

        router.registerPost("/api/echo", (req, res) -> {
            if (!authManager.isUserAuthorized(req, "user")) {
                HttpResponse.sendUnauthorized(res.writer);
                updateStats(false);
                return null;
            }

            String body = req.getBody();
            String response = "<html><body><h1>Echo Service</h1>" +
                    "<p>You sent: <pre>" + (body.isEmpty() ? "No data" : escapeHtml(body)) + "</pre></p>" +
                    "</body></html>";
            res.setBody(response);
            res.send();
            updateStats(true);
            return null;
        });

        // Default 404 handler
        router.registerGet("*", (req, res) -> {
            HttpResponse.sendError(res.writer, 404, "Not Found");
            updateStats(false);
            return null;
        });
    }

    public void handleClient(Socket clientSocket) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter writer = new PrintWriter(
                clientSocket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            HttpRequest request = HttpRequest.parse(reader);
            HttpResponse response = new HttpResponse(writer);

            if (request == null || request.getMethod() == null) {
                HttpResponse.sendError(writer, 400, "Bad Request");
                updateStats(false);
                return;
            }

            System.out.println("[" + clientSocket.getInetAddress().getHostAddress() + "] " + 
                    request.getMethod() + " " + request.getPath() + " " + request.getHttpVersion());

            // Route the request
            if (!router.handleRequest(request.getMethod(), request.getPath(), request, response)) {
                HttpResponse.sendError(writer, 404, "Not Found");
                updateStats(false);
            }

        } catch (IOException ex) {
            System.err.println("Error handling client: " + ex.getMessage());
            updateStats(false);
        } finally {
            try {
                clientSocket.close();
            } catch (IOException ex) {
                // Ignore
            }
        }
    }

    private void updateStats(boolean success) {
        statsLock.lock();
        try {
            totalRequests++;
            if (success) {
                successfulRequests++;
            } else {
                failedRequests++;
            }
        } finally {
            statsLock.unlock();
        }
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static void main(String[] args) {
        int port = 8010;
        int poolSize = 10;
        Server server = new Server(poolSize);

        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("╔════════════════════════════════════════════════════════╗");
            System.out.println("║   HTTP/1.1 Server with ThreadPoolExecutor              ║");
            System.out.println("║   Port: " + port + "                                   ║");
            System.out.println("║   Thread Pool Size: " + poolSize + "                              ║");
            System.out.println("║   Ready to accept connections...                       ║");
            System.out.println("╚════════════════════════════════════════════════════════╝");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                server.threadPool.execute(() -> server.handleClient(clientSocket));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            server.threadPool.shutdown();
        }
    }
}

// Inner class for PrintWriter access in HttpResponse
class HttpResponseWithWriter extends HttpResponse {
    public PrintWriter writer;
    
    public HttpResponseWithWriter(PrintWriter w) {
        super(w);
        this.writer = w;
    }
}