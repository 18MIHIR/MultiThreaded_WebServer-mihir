package SingleThreaded;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/**
 * Single-threaded HTTP/1.1 Server
 * Processes requests sequentially, one at a time
 * Very inefficient for concurrent access but useful for comparison
 */
public class Server {
    private static long totalRequests = 0;
    
    public void run() throws IOException, UnknownHostException{
        int port = 8010;
        ServerSocket socket = new ServerSocket(port);
        System.out.println("Single-threaded Server is listening on port: " + port);
        System.out.println("WARNING: This server can only handle ONE request at a time!");
        System.out.println("Other clients must wait for the current request to complete\n");
        
        while(true){
            Socket acceptedConnection = socket.accept();
            System.out.println("Connected to " + acceptedConnection.getRemoteSocketAddress());
            
            BufferedReader fromClient = new BufferedReader(
                    new InputStreamReader(acceptedConnection.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter toClient = new PrintWriter(
                    acceptedConnection.getOutputStream(), true, StandardCharsets.UTF_8);

            // Parse HTTP request
            String requestLine = fromClient.readLine();
            if (requestLine != null) {
                String[] parts = requestLine.split(" ");
                String method = parts.length > 0 ? parts[0] : "GET";
                String path = parts.length > 1 ? parts[1] : "/";

                System.out.println("[Single-threaded] " + method + " " + path);

                // Skip headers
                String line;
                while ((line = fromClient.readLine()) != null && !line.isEmpty()) {
                    // Consume headers
                }

                // Send response
                sendResponse(toClient, path);
                totalRequests++;
            }

            fromClient.close();
            toClient.close();
            acceptedConnection.close();
            
            System.out.println("Total requests processed: " + totalRequests + "\n");
        }
    }

    private void sendResponse(PrintWriter toClient, String path) {
        toClient.println("HTTP/1.1 200 OK");
        toClient.println("Content-Type: text/html; charset=UTF-8");
        toClient.println("Connection: close");
        
        String body;
        if (path.equals("/")) {
            body = "<html><body><h1>Single-threaded HTTP Server</h1>" +
                    "<p>Processes requests sequentially - NOT concurrent</p>" +
                    "<p>This is SLOW for high traffic!</p></body></html>";
        } else if (path.equals("/api/health")) {
            toClient.println("Content-Type: application/json");
            body = "{\"status\":\"healthy\",\"type\":\"single-threaded\"}";
        } else {
            toClient.println("HTTP/1.1 404 Not Found");
            body = "<html><body><h1>404 Not Found</h1></body></html>";
        }

        toClient.println("Content-Length: " + body.getBytes(StandardCharsets.UTF_8).length);
        toClient.println();
        toClient.print(body);
        toClient.flush();
    }

    public static void main(String[] args){
        Server server = new Server();
        try{
            server.run();
        }catch(Exception ex){
            ex.printStackTrace();
        }
    }
}