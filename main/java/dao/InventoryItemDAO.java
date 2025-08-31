package dao;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Inventory Item operations.
 * Simple, student-friendly code. No advanced logic.
 */
public class InventoryItemDAO {
    /**
     * Gets all inventory items from the database.
     * @return List of InventoryItem objects
     */
    public List<InventoryItem> getAllInventoryItems() {
        List<InventoryItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT ingredient_id, name, current_quantity, unit_of_measurement FROM Ingredients ORDER BY name");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                items.add(new InventoryItem(
                    rs.getInt("ingredient_id"),
                    rs.getString("name"),
                    rs.getInt("current_quantity"),
                    rs.getString("unit_of_measurement")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return items;
    }

    /**
     * Adds a new inventory item to the database.
     * @return true if successful, false otherwise
     */
    public boolean addInventoryItem(String name, int quantity, String unit) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO Ingredients (name, current_quantity, unit_of_measurement) VALUES (?, ?, ?)");) {
            stmt.setString(1, name);
            stmt.setInt(2, quantity);
            stmt.setString(3, unit);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates an existing inventory item in the database.
     * @return true if successful, false otherwise
     */
    public boolean updateInventoryItem(int itemId, String name, int quantity, String unit) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE Ingredients SET name = ?, current_quantity = ?, unit_of_measurement = ? WHERE ingredient_id = ?");) {
            
            // Enable auto-commit to ensure changes are saved
            conn.setAutoCommit(true);
            
            stmt.setString(1, name);
            stmt.setInt(2, quantity);
            stmt.setString(3, unit);
            stmt.setInt(4, itemId);
            
            int rowsUpdated = stmt.executeUpdate();
            System.out.println("DEBUG: Updated " + rowsUpdated + " rows for ingredient ID " + itemId + " with quantity " + quantity);
            
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes an inventory item from the database.
     * @return true if successful, false otherwise
     */
    public boolean deleteInventoryItem(int itemId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM Ingredients WHERE ingredient_id = ?");) {
            stmt.setInt(1, itemId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Simple data holder for inventory item.
     */
    public static class InventoryItem {
        public final int itemId;
        public final String name;
        public final int quantity;
        public final String unit;

        public InventoryItem(int itemId, String name, int quantity, String unit) {
            this.itemId = itemId;
            this.name = name;
            this.quantity = quantity;
            this.unit = unit;
        }
    }
}
