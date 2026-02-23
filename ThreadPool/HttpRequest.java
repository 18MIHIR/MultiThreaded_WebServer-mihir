package ThreadPool;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Parses HTTP/1.1 requests
 */
public class HttpRequest {
    private String method;
    private String path;
    private String httpVersion;
    private Map<String, String> headers;
    private String body;
    private String authHeader;

    public HttpRequest() {
        this.headers = new HashMap<>();
        this.body = "";
    }

    public static HttpRequest parse(BufferedReader reader) throws IOException {
        HttpRequest request = new HttpRequest();
        
        // Parse request line
        String requestLine = reader.readLine();
        if (requestLine == null) {
            return null;
        }

        String[] parts = requestLine.split(" ");
        if (parts.length < 3) {
            return null;
        }

        request.method = parts[0];
        request.path = parts[1];
        request.httpVersion = parts[2];

        // Parse headers
        String headerLine;
        int contentLength = 0;
        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
            int colonIndex = headerLine.indexOf(":");
            if (colonIndex > 0) {
                String headerName = headerLine.substring(0, colonIndex).trim();
                String headerValue = headerLine.substring(colonIndex + 1).trim();
                request.headers.put(headerName.toLowerCase(), headerValue);
                
                if (headerName.equalsIgnoreCase("Content-Length")) {
                    contentLength = Integer.parseInt(headerValue);
                }
                if (headerName.equalsIgnoreCase("Authorization")) {
                    request.authHeader = headerValue;
                }
            }
        }

        // Parse body if present
        if (contentLength > 0) {
            char[] buffer = new char[contentLength];
            reader.read(buffer, 0, contentLength);
            request.body = new String(buffer);
        }

        return request;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getHttpVersion() {
        return httpVersion;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public String getAuthHeader() {
        return authHeader;
    }

    public boolean isBasicAuth() {
        return authHeader != null && authHeader.startsWith("Basic ");
    }

    public String getBasicAuthCredentials() {
        if (isBasicAuth()) {
            return authHeader.substring(6);
        }
        return null;
    }

    @Override
    public String toString() {
        return String.format("%s %s %s", method, path, httpVersion);
    }
}
