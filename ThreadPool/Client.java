package ThreadPool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * HTTP/1.1 Client for testing the server
 */
public class Client {
    private String host;
    private int port;

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String sendRequest(String method, String path, String body, String username, String password) {
        try (Socket socket = new Socket(host, port);
             PrintWriter writer = new PrintWriter(
                socket.getOutputStream(), true, StandardCharsets.UTF_8);
             BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            // Build request
            writer.println(method + " " + path + " HTTP/1.1");
            writer.println("Host: " + host + ":" + port);
            writer.println("Connection: close");
            writer.println("User-Agent: ThreadPool-HTTP-Client/1.0");

            // Add authentication if provided
            if (username != null && password != null) {
                String credentials = username + ":" + password;
                String encoded = Base64.getEncoder().encodeToString(credentials.getBytes());
                writer.println("Authorization: Basic " + encoded);
            }

            // Add body if present
            if (body != null && !body.isEmpty()) {
                writer.println("Content-Type: application/x-www-form-urlencoded");
                writer.println("Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length);
                writer.println();
                writer.print(body);
            } else {
                writer.println();
            }

            writer.flush();

            // Read response
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }

            return response.toString();
        } catch (IOException ex) {
            return "ERROR: " + ex.getMessage();
        }
    }

    public String get(String path) {
        return sendRequest("GET", path, null, null, null);
    }

    public String getWithAuth(String path, String username, String password) {
        return sendRequest("GET", path, null, username, password);
    }

    public String post(String path, String body) {
        return sendRequest("POST", path, body, null, null);
    }

    public String postWithAuth(String path, String body, String username, String password) {
        return sendRequest("POST", path, body, username, password);
    }

    public static void main(String[] args) {
        Client client = new Client("localhost", 8010);

        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   HTTP/1.1 Client - Testing ThreadPool Server          ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");

        // Test 1: GET home page
        System.out.println("Test 1: GET /");
        System.out.println(client.get("/"));
        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 2: GET health endpoint
        System.out.println("Test 2: GET /api/health");
        System.out.println(client.get("/api/health"));
        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 3: GET stats without auth (should fail)
        System.out.println("Test 3: GET /api/stats (without auth - should fail)");
        System.out.println(client.get("/api/stats"));
        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 4: GET stats with auth
        System.out.println("Test 4: GET /api/stats (with admin credentials)");
        System.out.println(client.getWithAuth("/api/stats", "admin", "password123"));
        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 5: POST echo without auth
        System.out.println("Test 5: POST /api/echo (without auth - should fail)");
        System.out.println(client.post("/api/echo", "Hello Server"));
        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 6: POST echo with auth
        System.out.println("Test 6: POST /api/echo (with user credentials)");
        System.out.println(client.postWithAuth("/api/echo", "Hello Server", "user", "user123"));
        System.out.println("\n" + "=".repeat(60) + "\n");

        // Test 7: GET 404
        System.out.println("Test 7: GET /api/nonexistent (404)");
        System.out.println(client.get("/api/nonexistent"));
    }
}
