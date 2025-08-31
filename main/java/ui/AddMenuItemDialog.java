package ui;

import dao.MenuItemDAO;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for adding a new menu item to the restaurant menu.
 * Simple form for student projects. No advanced logic.
 */
public class AddMenuItemDialog extends JDialog {
    private JTextField nameField;
    private JTextField descriptionField;
    private JTextField priceField;
    private JButton addButton;
    private JButton cancelButton;
    private boolean itemAdded;

    /**
     * Creates the dialog for adding a menu item.
     * @param parent The parent frame.
     */
    public AddMenuItemDialog(JFrame parent) {
        super(parent, "Add Menu Item", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        itemAdded = false;
        initializeUI();
    }

    /**
     * Initializes the UI components for the dialog.
     */
    private void initializeUI() {
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Description:"));
        descriptionField = new JTextField();
        formPanel.add(descriptionField);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField();
        formPanel.add(priceField);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Add button action
        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                addMenuItem();
            }
        });

        // Cancel button action
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
    }

    /**
     * Attempts to add the menu item using the DAO.
     * Shows a message on success or failure.
     */
    private void addMenuItem() {
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        String priceText = priceField.getText().trim();
        double price = 0.0;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price. Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (name.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and description cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        MenuItemDAO dao = new MenuItemDAO();
        boolean success = dao.addMenuItem(name, description, price);
        if (success) {
            JOptionPane.showMessageDialog(this, "Menu item added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            itemAdded = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add menu item.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Returns true if a menu item was added.
     */
    public boolean isItemAdded() {
        return itemAdded;
    }
}
