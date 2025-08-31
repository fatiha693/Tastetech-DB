package ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Simple customer info panel - modular component.
 * Captures basic customer information.
 */
public class CustomerPanel extends JPanel {
    private JTextField nameField;
    private JTextField phoneField;

    /**
     * Constructor - creates customer panel.
     */
    public CustomerPanel() {
        initializeFields();
        setupPanel();
    }
    
    /**
     * Initialize fields first to avoid null pointer issues.
     */
    private void initializeFields() {
        nameField = new JTextField(15);
        phoneField = new JTextField(12);
    }

    /**
     * Basic panel setup.
     */
    private void setupPanel() {
        setLayout(new FlowLayout());
        setBorder(BorderFactory.createTitledBorder("Customer Information"));

        add(new JLabel("Name:"));
        add(nameField);

        add(new JLabel("Phone:"));
        add(phoneField);
    }

    /**
     * Get customer name.
     */
    public String getCustomerName() {
        if (nameField == null) {
            return "";
        }
        return nameField.getText().trim();
    }

    /**
     * Get customer phone.
     */
    public String getCustomerPhone() {
        if (phoneField == null) {
            return "";
        }
        return phoneField.getText().trim();
    }

    /**
     * Validate customer information.
     * Returns true if valid, false if invalid.
     * Does NOT show dialog - caller should handle that.
     */
    public boolean isValid() {
        if (nameField == null) {
            return false;
        }
        String name = getCustomerName();
        return !name.isEmpty();
    }

    /**
     * Validate and show error message if invalid.
     * Use this when you want to show the dialog.
     */
    public boolean validateAndShowError() {
        if (nameField == null) {
            JOptionPane.showMessageDialog(this, "Customer fields not initialized.");
            return false;
        }
        String name = getCustomerName();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name is required.");
            return false;
        }
        return true;
    }

    /**
     * Clear all fields.
     */
    public void clearFields() {
        if (nameField != null) {
            nameField.setText("");
        }
        if (phoneField != null) {
            phoneField.setText("");
        }
    }
}
