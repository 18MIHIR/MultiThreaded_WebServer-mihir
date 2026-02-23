import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Multi-threaded HTTP/1.1 Server
 * Creates a new thread for each client connection
 * Less efficient than ThreadPool for high concurrent loads
 */
public class Server {
    private static final AtomicLong totalRequests = new AtomicLong(0);
    private static final AtomicLong successfulRequests = new AtomicLong(0);

    public Consumer<Socket> getConsumer() {
        return (clientSocket) -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter writer = new PrintWriter(
                    clientSocket.getOutputStream(), true, StandardCharsets.UTF_8)) {

                // Parse HTTP request
                String requestLine = reader.readLine();
                if (requestLine == null) {
                    return;
                }

                String[] parts = requestLine.split(" ");
                String method = parts.length > 0 ? parts[0] : "GET";
                String path = parts.length > 1 ? parts[1] : "/";

                // Skip headers
                String line;
                while ((line = reader.readLine()) != null && !line.isEmpty()) {
                    // Consume headers
                }

                System.out.println("[" + clientSocket.getInetAddress().getHostAddress() + "] " + method + " " + path);

                // Send response
                sendResponse(writer, path);
                totalRequests.incrementAndGet();
                successfulRequests.incrementAndGet();

            } catch (IOException ex) {
                System.err.println("Error: " + ex.getMessage());
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException ex) {
                    // Ignore
                }
            }
        };
    }

    private void sendResponse(PrintWriter writer, String path) {
        writer.println("HTTP/1.1 200 OK");
        writer.println("Content-Type: text/html; charset=UTF-8");
        writer.println("Connection: close");
        
        String body;
        if (path.equals("/")) {
            body = "<html><body><h1>Multi-threaded HTTP Server</h1>" +
                    "<p>Each request handled by a separate thread</p></body></html>";
        } else if (path.equals("/api/health")) {
            writer.println("Content-Type: application/json");
            body = "{\"status\":\"healthy\"}";
        } else {
            writer.println("HTTP/1.1 404 Not Found");
            body = "<html><body><h1>404 Not Found</h1></body></html>";
        }

        writer.println("Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length);
        writer.println();
        writer.print(body);
        writer.flush();
    }
    
    public static void main(String[] args) {
        int port = 8010;
        Server server = new Server();
        
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Multi-threaded Server is listening on port " + port);
            System.out.println("WARNING: This approach creates a new thread per client");
            System.out.println("Not recommended for high concurrent loads\n");
            
            while (true) {
                Socket clientSocket = serverSocket.accept();
                
                // Create and start a new thread for each client
                Thread thread = new Thread(() -> server.getConsumer().accept(clientSocket));
                thread.start();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}