package util;

/**
 * Simple user session management
 * Stores information about the currently logged-in user
 */
public class UserSession {
    private static UserSession instance;
    private int userId;
    private String username;
    private String role;
    
    private UserSession() {
        // Private constructor for singleton
    }
    
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }
    
    public void login(int userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }
    
    public void logout() {
        this.userId = 0;
        this.username = null;
        this.role = null;
    }
    
    public boolean isLoggedIn() {
        return username != null;
    }
    
    // Getters
    public int getUserId() {
        return userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getRole() {
        return role;
    }
    
    // Role checking methods
    public boolean isManager() {
        return "Manager".equals(role);
    }
    
    public boolean isChef() {
        return "Chef".equals(role);
    }
    
    public boolean isWaiter() {
        return "Waiter".equals(role);
    }
}
