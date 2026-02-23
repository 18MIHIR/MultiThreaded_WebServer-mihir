package ThreadPool;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Basic HTTP authentication manager
 */
public class AuthManager {
    private Map<String, String> users;

    public AuthManager() {
        this.users = new HashMap<>();
    }

    public void addUser(String username, String password) {
        users.put(username, password);
    }

    public boolean authenticate(String credentials) {
        if (credentials == null) {
            return false;
        }

        try {
            String decoded = new String(Base64.getDecoder().decode(credentials));
            String[] parts = decoded.split(":", 2);
            
            if (parts.length != 2) {
                return false;
            }

            String username = parts[0];
            String password = parts[1];

            return users.containsKey(username) && users.get(username).equals(password);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isUserAuthorized(HttpRequest request, String requiredRole) {
        if (!request.isBasicAuth()) {
            return false;
        }
        
        String credentials = request.getBasicAuthCredentials();
        return authenticate(credentials);
    }
}
