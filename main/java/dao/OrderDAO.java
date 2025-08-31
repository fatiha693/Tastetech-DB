package dao;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Order operations.
 * Simple, student-friendly code. No advanced logic.
 */
public class OrderDAO {
    
    /**
     * Creates a new order in the database.
     * @param customerId Customer ID
     * @param totalAmount Total order amount
     * @return the generated order ID, or -1 if failed
     */
    public int createOrder(int customerId, double totalAmount) {
        Connection conn = null;
        PreparedStatement insertStmt = null;
        PreparedStatement selectStmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            
            // Insert order
            String insertSql = "INSERT INTO Orders (customer_id, total_amount, status) VALUES (?, ?, 'Pending')";
            insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setInt(1, customerId);
            insertStmt.setDouble(2, totalAmount);
            
            int rowsInserted = insertStmt.executeUpdate();
            if (rowsInserted > 0) {
                // Get the generated order ID
                String selectSql = "SELECT order_id FROM Orders WHERE customer_id = ? AND ROWNUM = 1 ORDER BY order_id DESC";
                selectStmt = conn.prepareStatement(selectSql);
                selectStmt.setInt(1, customerId);
                rs = selectStmt.executeQuery();
                
                if (rs.next()) {
                    return rs.getInt("order_id");
                }
            }
            return -1;
            
        } catch (SQLException e) {
            System.out.println("Error creating order: " + e.getMessage());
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
     * Adds an item to an order.
     * @param orderId Order ID
     * @param itemId Menu item ID
     * @param quantity Quantity ordered
     * @param pricePerUnit Price per unit
     * @return true if successful, false otherwise
     */
    public boolean addOrderItem(int orderId, int itemId, int quantity, double pricePerUnit) {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "INSERT INTO Order_Items (order_id, item_id, quantity, price_per_unit) VALUES (?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, orderId);
            stmt.setInt(2, itemId);
            stmt.setInt(3, quantity);
            stmt.setDouble(4, pricePerUnit);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.out.println("Error adding order item: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            // Close resources
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
     * Gets all orders from the database.
     * @return List of Order objects
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.order_id, o.customer_id, c.name, o.order_date, o.total_amount, o.status " +
                    "FROM Orders o JOIN Customers c ON o.customer_id = c.customer_id " +
                    "ORDER BY o.order_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                orders.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getTimestamp("order_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error getting orders: " + e.getMessage());
        }
        return orders;
    }
    
    /**
     * Gets order items for a specific order.
     * @param orderId Order ID
     * @return List of OrderItem objects
     */
    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.item_id, m.name, oi.quantity, oi.price_per_unit " +
                    "FROM Order_Items oi JOIN Menu_Items m ON oi.item_id = m.item_id " +
                    "WHERE oi.order_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price_per_unit")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error getting order items: " + e.getMessage());
        }
        return items;
    }
    
    /**
     * Updates order status.
     * @param orderId Order ID
     * @param status New status (Pending, Completed, Cancelled)
     * @return true if successful, false otherwise
     */
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE Orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating order status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Deletes an order and its items.
     * @param orderId Order ID
     * @return true if successful, false otherwise
     */
    public boolean deleteOrder(int orderId) {
        // Order items will be deleted automatically due to CASCADE constraint
        String sql = "DELETE FROM Orders WHERE order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting order: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Simple data holder for order information.
     */
    public static class Order {
        public final int orderId;
        public final int customerId;
        public final String customerName;
        public final Timestamp orderDate;
        public final double totalAmount;
        public final String status;
        
        public Order(int orderId, int customerId, String customerName, 
                    Timestamp orderDate, double totalAmount, String status) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.customerName = customerName;
            this.orderDate = orderDate;
            this.totalAmount = totalAmount;
            this.status = status;
        }
    }
    
    /**
     * Simple data holder for order item information.
     */
    public static class OrderItem {
        public final int itemId;
        public final String itemName;
        public final int quantity;
        public final double pricePerUnit;
        
        public OrderItem(int itemId, String itemName, int quantity, double pricePerUnit) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.quantity = quantity;
            this.pricePerUnit = pricePerUnit;
        }
        
        public double getSubtotal() {
            return quantity * pricePerUnit;
        }
    }
    
    /**
     * Deducts ingredient quantities for a menu item using stored procedure.
     * @param itemId Menu item ID
     * @param quantity Quantity ordered
     * @return true if successful, false otherwise
     */
    public boolean deductIngredients(int itemId, int quantity) {
        Connection conn = null;
        java.sql.CallableStatement stmt = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "{call deduct_ingredient_quantity(?, ?)}";
            stmt = conn.prepareCall(sql);
            
            stmt.setInt(1, itemId);
            stmt.setInt(2, quantity);
            
            stmt.execute();
            return true;
            
        } catch (SQLException e) {
            System.out.println("Error deducting ingredients: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
     * Generates invoice for an order using stored procedure.
     * @param orderId Order ID
     * @return Invoice text or error message
     */
    public String generateInvoice(int orderId) {
        Connection conn = null;
        java.sql.CallableStatement stmt = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "{call generate_invoice(?, ?)}";
            stmt = conn.prepareCall(sql);
            
            stmt.setInt(1, orderId);
            stmt.registerOutParameter(2, java.sql.Types.CLOB);
            
            stmt.execute();
            
            java.sql.Clob clob = stmt.getClob(2);
            if (clob != null) {
                return clob.getSubString(1, (int) clob.length());
            }
            return "Error: No invoice generated";
            
        } catch (SQLException e) {
            System.out.println("Error generating invoice: " + e.getMessage());
            e.printStackTrace();
            return "Error generating invoice: " + e.getMessage();
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
     * Gets orders for a specific date.
     * @param date Date in format YYYY-MM-DD
     * @return List of orders for that date
     */
    public List<Order> getOrdersByDate(String date) {
        List<Order> orders = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT o.order_id, o.customer_id, c.name, o.order_date, o.total_amount, o.status " +
                        "FROM Orders o JOIN Customers c ON o.customer_id = c.customer_id " +
                        "WHERE DATE(o.order_date) = DATE(?) ORDER BY o.order_date DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, date);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                orders.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getTimestamp("order_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error getting orders by date: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
        return orders;
    }
    
    /**
     * Gets orders for a specific month.
     * @param month Month in format YYYY-MM
     * @return List of orders for that month
     */
    public List<Order> getOrdersByMonth(String month) {
        List<Order> orders = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            String sql = "SELECT o.order_id, o.customer_id, c.name, o.order_date, o.total_amount, o.status " +
                        "FROM Orders o JOIN Customers c ON o.customer_id = c.customer_id " +
                        "WHERE TO_CHAR(o.order_date, 'YYYY-MM') = ? ORDER BY o.order_date DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, month);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                orders.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getTimestamp("order_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error getting orders by month: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
        return orders;
    }
}
