package ui;

import dao.InventoryItemDAO;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for adding a new inventory item.
 * Simple, student-friendly code. No advanced logic.
 */
public class AddInventoryItemDialog extends JDialog {
    private JTextField nameField;
    private JTextField quantityField;
    private JTextField unitField;
    private JButton addButton;
    private JButton cancelButton;
    private boolean itemAdded;

    public AddInventoryItemDialog(JFrame parent) {
        super(parent, "Add Inventory Item", true);
        setSize(350, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        itemAdded = false;
        initializeUI();
    }

    private void initializeUI() {
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Unit:"));
        unitField = new JTextField();
        formPanel.add(unitField);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        addButton = new JButton("Add");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                addInventoryItem();
            }
        });
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
    }

    private void addInventoryItem() {
        String name = nameField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String unit = unitField.getText().trim();
        int quantity = 0;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity. Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (name.isEmpty() || unit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and unit cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        InventoryItemDAO dao = new InventoryItemDAO();
        boolean success = dao.addInventoryItem(name, quantity, unit);
        if (success) {
            JOptionPane.showMessageDialog(this, "Inventory item added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            itemAdded = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add inventory item.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isItemAdded() {
        return itemAdded;
    }
}
