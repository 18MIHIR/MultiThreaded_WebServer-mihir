package ThreadPool;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Simple HTTP request router
 */
public class Router {
    private Map<String, BiFunction<HttpRequest, HttpResponse, Void>> getRoutes;
    private Map<String, BiFunction<HttpRequest, HttpResponse, Void>> postRoutes;

    public Router() {
        this.getRoutes = new HashMap<>();
        this.postRoutes = new HashMap<>();
    }

    public void registerGet(String path, BiFunction<HttpRequest, HttpResponse, Void> handler) {
        getRoutes.put(path, handler);
    }

    public void registerPost(String path, BiFunction<HttpRequest, HttpResponse, Void> handler) {
        postRoutes.put(path, handler);
    }

    public boolean handleRequest(String method, String path, HttpRequest request, HttpResponse response) {
        Map<String, BiFunction<HttpRequest, HttpResponse, Void>> routes = 
            method.equals("GET") ? getRoutes : postRoutes;

        // Try exact path match first
        if (routes.containsKey(path)) {
            routes.get(path).apply(request, response);
            return true;
        }

        // Try wildcard pattern matching
        for (String registeredPath : routes.keySet()) {
            if (registeredPath.equals("*") || pathMatches(path, registeredPath)) {
                routes.get(registeredPath).apply(request, response);
                return true;
            }
        }

        return false;
    }

    private boolean pathMatches(String path, String pattern) {
        if (pattern.endsWith("/*")) {
            String prefix = pattern.substring(0, pattern.length() - 2);
            return path.startsWith(prefix);
        }
        return path.equals(pattern);
    }
}
