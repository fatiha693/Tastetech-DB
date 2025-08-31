package ui;

import dao.MenuItemDAO;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for editing an existing menu item.
 * Simple form for student projects. No advanced logic.
 */
public class EditMenuItemDialog extends JDialog {
    private JTextField nameField;
    private JTextField descriptionField;
    private JTextField priceField;
    private JCheckBox availableCheckBox;
    private JButton saveButton;
    private JButton cancelButton;
    private boolean itemUpdated;
    private int itemId;

    /**
     * Creates the dialog for editing a menu item.
     * @param parent The parent frame.
     * @param item The menu item to edit.
     */
    public EditMenuItemDialog(JFrame parent, MenuItemDAO.MenuItem item) {
        super(parent, "Edit Menu Item", true);
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        itemUpdated = false;
        itemId = item.itemId;
        initializeUI(item);
    }

    /**
     * Initializes the UI components for the dialog.
     */
    private void initializeUI(MenuItemDAO.MenuItem item) {
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField(item.name);
        formPanel.add(nameField);

        formPanel.add(new JLabel("Description:"));
        descriptionField = new JTextField(item.description);
        formPanel.add(descriptionField);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField(String.valueOf(item.price));
        formPanel.add(priceField);

        formPanel.add(new JLabel("Available:"));
        availableCheckBox = new JCheckBox();
        availableCheckBox.setSelected("Available".equals(item.availability));
        formPanel.add(availableCheckBox);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Save button action
        saveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateMenuItem();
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
     * Attempts to update the menu item using the DAO.
     * Shows a message on success or failure.
     */
    private void updateMenuItem() {
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        String priceText = priceField.getText().trim();
        boolean available = availableCheckBox.isSelected();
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
        boolean success = dao.updateMenuItem(itemId, name, description, price, available);
        if (success) {
            JOptionPane.showMessageDialog(this, "Menu item updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            itemUpdated = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update menu item.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Returns true if the menu item was updated.
     */
    public boolean isItemUpdated() {
        return itemUpdated;
    }
}
