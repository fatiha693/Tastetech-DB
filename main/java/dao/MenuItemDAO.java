package dao;

import db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuItemDAO {
    // Get all menu items
    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT item_id, name, description, price, availability_status FROM Menu_Items ORDER BY name");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                items.add(new MenuItem(
                    rs.getInt("item_id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getInt("availability_status") == 1 ? "Available" : "Unavailable"
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return items;
    }

    // Search menu items by name or description
    public List<MenuItem> searchMenuItems(String search) {
        List<MenuItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT item_id, name, description, price, availability_status FROM Menu_Items WHERE LOWER(name) LIKE LOWER(?) OR LOWER(description) LIKE LOWER(?) ORDER BY name")) {
            String pattern = "%" + search + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new MenuItem(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("availability_status") == 1 ? "Available" : "Unavailable"
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return items;
    }

    // Filter menu items by availability
    public List<MenuItem> filterByAvailability(boolean available) {
        List<MenuItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT item_id, name, description, price, availability_status FROM Menu_Items WHERE availability_status = ? ORDER BY name")) {
            stmt.setInt(1, available ? 1 : 0);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new MenuItem(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getInt("availability_status") == 1 ? "Available" : "Unavailable"
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return items;
    }

    // Add a menu item
    public boolean addMenuItem(String name, String description, double price) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO Menu_Items (name, description, price, availability_status) VALUES (?, ?, ?, 1)")) {
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setDouble(3, price);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Update a menu item
    public boolean updateMenuItem(int id, String name, String description, double price, boolean available) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE Menu_Items SET name = ?, description = ?, price = ?, availability_status = ? WHERE item_id = ?")) {
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setDouble(3, price);
            stmt.setInt(4, available ? 1 : 0);
            stmt.setInt(5, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Delete a menu item
    public boolean deleteMenuItem(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM Menu_Items WHERE item_id = ?")) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    // Simple data holder for menu item
    public static class MenuItem {
        public final int itemId;
        public final String name;
        public final String description;
        public final double price;
        public final String availability;

        public MenuItem(int itemId, String name, String description, double price, String availability) {
            this.itemId = itemId;
            this.name = name;
            this.description = description;
            this.price = price;
            this.availability = availability;
        }
    }
}
// Removed duplicate and incorrect MenuItem class
            
