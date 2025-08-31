package ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple shopping cart panel - modular component.
 * Manages cart items and total calculation.
 */
public class CartPanel extends JPanel {
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;
    private List<CartItem> cartItems;
    private double totalAmount;

    /**
     * Constructor - creates cart panel.
     */
    public CartPanel() {
        cartItems = new ArrayList<>();
        totalAmount = 0.0;
        setupPanel();
    }

    /**
     * Basic panel setup.
     */
    private void setupPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Shopping Cart"));
        
        // Create table
        String[] columns = {"Item", "Price", "Quantity", "Total"};
        tableModel = new DefaultTableModel(columns, 0);
        cartTable = new JTable(tableModel);
        
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        
        // Total label
        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(totalLabel, BorderLayout.SOUTH);
    }

    /**
     * Add item to cart.
     */
    public void addItem(int itemId, String itemName, double price, int quantity) {
        CartItem item = new CartItem(itemId, itemName, price, quantity);
        cartItems.add(item);
        updateDisplay();
    }

    /**
     * Remove selected item from cart.
     */
    public void removeSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow != -1) {
            cartItems.remove(selectedRow);
            updateDisplay();
        }
    }

    /**
     * Clear all items from cart.
     */
    public void clearCart() {
        cartItems.clear();
        updateDisplay();
    }

    /**
     * Update cart display.
     */
    private void updateDisplay() {
        tableModel.setRowCount(0);
        totalAmount = 0.0;
        
        for (CartItem item : cartItems) {
            double itemTotal = item.price * item.quantity;
            totalAmount += itemTotal;
            
            Object[] row = {
                item.name,
                "$" + item.price,
                item.quantity,
                "$" + String.format("%.2f", itemTotal)
            };
            tableModel.addRow(row);
        }
        
        totalLabel.setText("Total: $" + String.format("%.2f", totalAmount));
    }

    /**
     * Get cart items.
     */
    public List<CartItem> getCartItems() {
        return cartItems;
    }

    /**
     * Get total amount.
     */
    public double getTotalAmount() {
        return totalAmount;
    }

    /**
     * Check if cart is empty.
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    /**
     * Simple cart item class.
     */
    public static class CartItem {
        public final int itemId;
        public final String name;
        public final double price;
        public final int quantity;

        public CartItem(int itemId, String name, double price, int quantity) {
            this.itemId = itemId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }
    }
}
