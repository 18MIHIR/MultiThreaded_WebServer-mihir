package ThreadPool;

import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

/**
 * Builds and sends HTTP/1.1 responses
 */
public class HttpResponse {
    private int statusCode;
    private String statusMessage;
    private Map<String, String> headers;
    private String body;
    public PrintWriter writer;

    public HttpResponse(PrintWriter writer) {
        this.writer = writer;
        this.headers = new HashMap<>();
        this.statusCode = 200;
        this.statusMessage = "OK";
        this.body = "";
        
        // Default headers
        setHeader("Content-Type", "text/html; charset=UTF-8");
        setHeader("Connection", "close");
    }

    public void setStatusCode(int code, String message) {
        this.statusCode = code;
        this.statusMessage = message;
    }

    public void setHeader(String name, String value) {
        headers.put(name, value);
    }

    public void setBody(String body) {
        this.body = body;
        setHeader("Content-Length", String.valueOf(body.getBytes().length));
    }

    public void send() {
        // Status line
        writer.println("HTTP/1.1 " + statusCode + " " + statusMessage);

        // Headers
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            writer.println(entry.getKey() + ": " + entry.getValue());
        }

        // Empty line
        writer.println();

        // Body
        if (!body.isEmpty()) {
            writer.print(body);
        }

        writer.flush();
    }

    public static HttpResponse sendError(PrintWriter writer, int statusCode, String statusMessage) {
        HttpResponse response = new HttpResponse(writer);
        response.setStatusCode(statusCode, statusMessage);
        String errorBody = "<html><body><h1>" + statusCode + " " + statusMessage + "</h1></body></html>";
        response.setBody(errorBody);
        response.send();
        return response;
    }

    public static HttpResponse sendUnauthorized(PrintWriter writer) {
        HttpResponse response = new HttpResponse(writer);
        response.setHeader("WWW-Authenticate", "Basic realm=\"Secure Area\"");
        response.setStatusCode(401, "Unauthorized");
        response.setBody("<html><body><h1>401 Unauthorized</h1><p>Please provide valid credentials</p></body></html>");
        response.send();
        return response;
    }
}
