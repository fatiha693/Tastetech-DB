package ui;

import dao.InventoryItemDAO;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for editing an inventory item.
 * Simple, student-friendly code. No advanced logic.
 */
public class EditInventoryItemDialog extends JDialog {
    private JTextField nameField;
    private JTextField quantityField;
    private JTextField unitField;
    private JButton saveButton;
    private JButton cancelButton;
    private boolean itemUpdated;
    private int itemId;

    public EditInventoryItemDialog(JFrame parent, InventoryItemDAO.InventoryItem item) {
        super(parent, "Edit Inventory Item", true);
        setSize(350, 250);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        itemUpdated = false;
        itemId = item.itemId;
        initializeUI(item);
    }

    private void initializeUI(InventoryItemDAO.InventoryItem item) {
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField(item.name);
        formPanel.add(nameField);

        formPanel.add(new JLabel("Quantity:"));
        quantityField = new JTextField(String.valueOf(item.quantity));
        formPanel.add(quantityField);

        formPanel.add(new JLabel("Unit:"));
        unitField = new JTextField(item.unit);
        formPanel.add(unitField);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        saveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateInventoryItem();
            }
        });
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
    }

    private void updateInventoryItem() {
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
        boolean success = dao.updateInventoryItem(itemId, name, quantity, unit);
        if (success) {
            JOptionPane.showMessageDialog(this, "Inventory item updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            itemUpdated = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update inventory item.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isItemUpdated() {
        return itemUpdated;
    }
}
