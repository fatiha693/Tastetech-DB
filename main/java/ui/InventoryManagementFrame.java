package ui;

import dao.InventoryItemDAO;
import util.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Frame for viewing inventory items in the restaurant.
 * Simple, student-friendly code. No advanced logic.
 */
public class InventoryManagementFrame extends JFrame {
    private UserSession session;
    private InventoryItemDAO inventoryItemDAO;
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton;

    /**
     * Creates the inventory management frame.
     */
    public InventoryManagementFrame() {
        session = UserSession.getInstance();
        inventoryItemDAO = new InventoryItemDAO();
        initializeUI();
        loadInventoryItems();
    }

    /**
     * Initializes the UI components for the frame.
     */
    private void initializeUI() {
        setTitle("Inventory Management");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Inventory Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Table panel
        String[] columnNames = {"ID", "Name", "Quantity", "Unit"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setFont(new Font("Arial", Font.PLAIN, 14));
        inventoryTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0; gbc.gridy = 0;
        addButton = new JButton("Add Ingredient");
        addButton.setBackground(new Color(76, 175, 80)); // Green
        addButton.setForeground(Color.WHITE);
        addButton.setToolTipText("Add a new ingredient to inventory");
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);
        addButton.setFont(buttonFont);
        buttonPanel.add(addButton, gbc);

        gbc.gridx = 1;
        editButton = new JButton("Update Ingredient");
        editButton.setBackground(new Color(33, 150, 243)); // Blue
        editButton.setForeground(Color.WHITE);
        editButton.setToolTipText("Update selected ingredient details");
        editButton.setFont(buttonFont);
        buttonPanel.add(editButton, gbc);

        gbc.gridx = 2;
        deleteButton = new JButton("Delete Ingredient");
        deleteButton.setBackground(new Color(244, 67, 54)); // Red
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setToolTipText("Delete selected ingredient from inventory");
        deleteButton.setFont(buttonFont);
        buttonPanel.add(deleteButton, gbc);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add button logic
        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showAddDialog();
            }
        });
        // Edit button logic
        editButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                showEditDialog();
            }
        });
        // Delete button logic
        deleteButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteSelectedItem();
            }
        });

        add(mainPanel);
    }

    /**
     * Loads inventory items from the database and displays them in the table.
     */
    private void loadInventoryItems() {
        tableModel.setRowCount(0);
        List<InventoryItemDAO.InventoryItem> items = inventoryItemDAO.getAllInventoryItems();
        for (int i = 0; i < items.size(); i++) {
            InventoryItemDAO.InventoryItem item = items.get(i);
            Object[] rowData = {
                item.itemId, // ingredient_id
                item.name,
                item.quantity, // current_quantity
                item.unit // unit_of_measurement
            };
            tableModel.addRow(rowData);
        }
        setTitle("Inventory Management - " + items.size() + " items");
    }

    /**
     * Shows the dialog to add a new inventory item.
     * If the item is added, refreshes the table.
     */
    private void showAddDialog() {
        AddInventoryItemDialog dialog = new AddInventoryItemDialog(this);
        dialog.setVisible(true);
        if (dialog.isItemAdded()) {
            loadInventoryItems();
        }
    }

    /**
     * Shows the dialog to edit the selected inventory item.
     * If the item is updated, refreshes the table.
     */
    private void showEditDialog() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an inventory item to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        int quantity = (Integer) tableModel.getValueAt(selectedRow, 2);
        String unit = (String) tableModel.getValueAt(selectedRow, 3);
        InventoryItemDAO.InventoryItem item = new InventoryItemDAO.InventoryItem(itemId, name, quantity, unit);
        EditInventoryItemDialog dialog = new EditInventoryItemDialog(this, item);
        dialog.setVisible(true);
        if (dialog.isItemUpdated()) {
            loadInventoryItems();
        }
    }

    /**
     * Deletes the selected inventory item from the table and database.
     * Shows confirmation dialog before deletion and user feedback after.
     */
    private void deleteSelectedItem() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an inventory item to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String itemName = (String) tableModel.getValueAt(selectedRow, 1);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete '" + itemName + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
            boolean deleted = inventoryItemDAO.deleteInventoryItem(itemId);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Inventory item deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadInventoryItems();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete inventory item.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
