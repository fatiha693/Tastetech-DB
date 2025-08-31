package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import dao.CustomerDAO;
import dao.OrderDAO;
import ui.components.MenuPanel;
import ui.components.CartPanel;
import ui.components.CustomerPanel;

/**
 * Simple order frame using modular components.
 * Student-friendly design with clear separation.
 */
public class OrderFrame extends JFrame {
    private CustomerDAO customerDAO;
    private OrderDAO orderDAO;
    
    // Modular components
    private MenuPanel menuPanel;
    private CartPanel cartPanel;
    private CustomerPanel customerPanel;
    
    // Simple buttons
    private JButton addToCartButton;
    private JButton removeFromCartButton;
    private JButton placeOrderButton;

    /**
     * Constructor - simple setup.
     */
    public OrderFrame() {
        customerDAO = new CustomerDAO();
        orderDAO = new OrderDAO();
        
        setupFrame();
        createComponents();
        setupButtons();
    }

    /**
     * Basic frame setup.
     */
    private void setupFrame() {
        setTitle("Order Management");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    /**
     * Create modular components.
     */
    private void createComponents() {
        // Create modular panels
        menuPanel = new MenuPanel();
        cartPanel = new CartPanel();
        customerPanel = new CustomerPanel();
        
        // Layout panels
        add(menuPanel, BorderLayout.WEST);
        add(cartPanel, BorderLayout.CENTER);
        add(customerPanel, BorderLayout.NORTH);
    }

    /**
     * Setup simple buttons.
     */
    private void setupButtons() {
        JPanel buttonPanel = new JPanel();
        
        addToCartButton = new JButton("Add to Cart");
        removeFromCartButton = new JButton("Remove Item");
        placeOrderButton = new JButton("Place Order");
        
        // Style buttons with appropriate colors
        styleButton(addToCartButton, new Color(46, 125, 50), Color.WHITE); // Green for add
        styleButton(removeFromCartButton, new Color(211, 47, 47), Color.WHITE); // Red for remove
        styleButton(placeOrderButton, new Color(25, 118, 210), Color.WHITE); // Blue for place order
        
        // Simple button actions
        addToCartButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addItemToCart();
            }
        });
        
        removeFromCartButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cartPanel.removeSelectedItem();
            }
        });
        
        placeOrderButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                placeOrder();
            }
        });
        
        buttonPanel.add(addToCartButton);
        buttonPanel.add(removeFromCartButton);
        buttonPanel.add(placeOrderButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Add selected item to cart.
     */
    private void addItemToCart() {
        Object[] selectedItem = menuPanel.getSelectedItem();
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, "Please select a menu item.");
            return;
        }
        
        String quantityStr = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
        if (quantityStr == null) return;
        
        try {
            int quantity = Integer.parseInt(quantityStr);
            if (quantity <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive.");
                return;
            }
            
            int itemId = (Integer) selectedItem[0];
            String itemName = (String) selectedItem[1];
            double price = (Double) selectedItem[2];
            
            cartPanel.addItem(itemId, itemName, price, quantity);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.");
        }
    }

    /**
     * Place order - simple process.
     */
    private void placeOrder() {
        // Basic validation
        if (cartPanel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }
        
        if (!customerPanel.validateAndShowError()) {
            return;
        }
        
        try {
            // Create customer
            int customerId = customerDAO.addCustomer(
                customerPanel.getCustomerName(), 
                customerPanel.getCustomerPhone()
            );
            
            // Create order
            int orderId = orderDAO.createOrder(customerId, cartPanel.getTotalAmount());
            
            // Add order items
            for (CartPanel.CartItem item : cartPanel.getCartItems()) {
                orderDAO.addOrderItem(orderId, item.itemId, item.quantity, item.price);
                orderDAO.deductIngredients(item.itemId, item.quantity);
            }
            
            // Complete order
            orderDAO.updateOrderStatus(orderId, "Completed");
            
            // Generate invoice
            String invoice = orderDAO.generateInvoice(orderId);
            JOptionPane.showMessageDialog(this, invoice, "Invoice", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear form
            cartPanel.clearCart();
            customerPanel.clearFields();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error placing order: " + e.getMessage());
        }
    }
    
    /**
     * Style button with custom colors.
     */
    private void styleButton(JButton button, Color backgroundColor, Color textColor) {
        button.setBackground(backgroundColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setPreferredSize(new Dimension(120, 35));
        button.setFont(new Font("Arial", Font.BOLD, 12));
    }
}
