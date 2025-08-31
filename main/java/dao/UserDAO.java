package dao;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for User operations
 * Handles all database operations related to users
 */
public class UserDAO {
    
    /**
     * Authenticate user with username and password
     * @param username User's username
     * @param password User's password
     * @return User data if authentication successful, null otherwise
     */
    public UserData authenticateUser(String username, String password) {
        String sql = "SELECT user_id, username, role FROM Users WHERE username = ? AND password = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new UserData(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("role")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during authentication: " + e.getMessage());
        }
        
        return null; // Authentication failed
    }
    
    /**
     * Create a new user in the system
     * @param username User's username
     * @param password User's password
     * @param role User's role (Manager, Chef, Waiter)
     * @return true if user created successfully, false otherwise
     */
    public boolean createUser(String username, String password, String role) {
        // Check if username already exists
        if (userExists(username)) {
            return false;
        }
        
        String sql = "INSERT INTO Users (username, password, role) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if username already exists
     * @param username Username to check
     * @return true if exists, false otherwise
     */
    private boolean userExists(String username) {
        String sql = "SELECT COUNT(*) FROM Users WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking if user exists: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Simple data holder for user information
     */
    public static class UserData {
        private final int userId;
        private final String username;
        private final String role;
        
        public UserData(int userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }
        
        public int getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
    }
}
