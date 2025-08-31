package dao;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Customer operations.
 * Simple, student-friendly code. No advanced logic.
 */
public class CustomerDAO {
    
    /**
     * Adds a new customer to the database.
     * @param name Customer name
     * @param phone Customer phone number (optional)
     * @return the generated customer ID, or -1 if failed
     */
    public int addCustomer(String name, String phone) {
        Connection conn = null;
        PreparedStatement insertStmt = null;
        PreparedStatement selectStmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            
            // Insert customer
            String insertSql = "INSERT INTO Customers (name, phone_number) VALUES (?, ?)";
            insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setString(1, name);
            
            if (phone == null || phone.trim().isEmpty()) {
                insertStmt.setNull(2, java.sql.Types.VARCHAR);
            } else {
                insertStmt.setString(2, phone.trim());
            }
            
            int rowsInserted = insertStmt.executeUpdate();
            if (rowsInserted > 0) {
                // Get the generated customer ID
                String selectSql = "SELECT customer_id FROM Customers WHERE name = ? AND ROWNUM = 1 ORDER BY customer_id DESC";
                selectStmt = conn.prepareStatement(selectSql);
                selectStmt.setString(1, name);
                rs = selectStmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("customer_id");
                }
            }
            return -1;
            
        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
            e.printStackTrace();
            return -1;
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (selectStmt != null) selectStmt.close();
                if (insertStmt != null) insertStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
     * Gets all customers from the database.
     * @return List of Customer objects
     */
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT customer_id, name, phone_number FROM Customers ORDER BY name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                customers.add(new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getString("phone_number")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error getting customers: " + e.getMessage());
        }
        return customers;
    }
    
    /**
     * Gets a customer by ID.
     * @param customerId The customer ID
     * @return Customer object or null if not found
     */
    public Customer getCustomerById(int customerId) {
        String sql = "SELECT customer_id, name, phone_number FROM Customers WHERE customer_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("phone_number")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting customer: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Updates an existing customer in the database.
     * @param customerId Customer ID
     * @param name Customer name
     * @param phone Customer phone number
     * @return true if successful, false otherwise
     */
    public boolean updateCustomer(int customerId, String name, String phone) {
        String sql = "UPDATE Customers SET name = ?, phone_number = ? WHERE customer_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            stmt.setString(2, phone.isEmpty() ? null : phone);
            stmt.setInt(3, customerId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Deletes a customer from the database.
     * @param customerId Customer ID
     * @return true if successful, false otherwise
     */
    public boolean deleteCustomer(int customerId) {
        String sql = "DELETE FROM Customers WHERE customer_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Simple data holder for customer information.
     */
    public static class Customer {
        public final int customerId;
        public final String name;
        public final String phoneNumber;
        
        public Customer(int customerId, String name, String phoneNumber) {
            this.customerId = customerId;
            this.name = name;
            this.phoneNumber = phoneNumber;
        }
    }
}
