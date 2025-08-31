package ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import dao.MenuItemDAO;

/**
 * Simple menu display panel - modular component.
 * Shows available menu items in a table.
 */
public class MenuPanel extends JPanel {
    private JTable menuTable;
    private DefaultTableModel tableModel;
    private MenuItemDAO menuDAO;

    /**
     * Constructor - creates menu panel.
     */
    public MenuPanel() {
        menuDAO = new MenuItemDAO();
        setupPanel();
        loadMenuItems();
    }

    /**
     * Basic panel setup.
     */
    private void setupPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Menu Items"));
        
        // Create table
        String[] columns = {"ID", "Name", "Price"};
        tableModel = new DefaultTableModel(columns, 0);
        menuTable = new JTable(tableModel);
        
        // Hide ID column
        menuTable.getColumnModel().getColumn(0).setMinWidth(0);
        menuTable.getColumnModel().getColumn(0).setMaxWidth(0);
        
        add(new JScrollPane(menuTable), BorderLayout.CENTER);
    }

    /**
     * Load menu items from database.
     */
    private void loadMenuItems() {
        try {
            tableModel.setRowCount(0);
            List<MenuItemDAO.MenuItem> items = menuDAO.getAllMenuItems();
            
            for (MenuItemDAO.MenuItem item : items) {
                if ("Available".equals(item.availability)) {
                    Object[] row = {item.itemId, item.name, "$" + item.price};
                    tableModel.addRow(row);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading menu: " + e.getMessage());
        }
    }

    /**
     * Get selected menu item details.
     * @return array with [itemId, itemName, price] or null if none selected
     */
    public Object[] getSelectedItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }
        
        int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String itemName = (String) tableModel.getValueAt(selectedRow, 1);
        String priceStr = (String) tableModel.getValueAt(selectedRow, 2);
        double price = Double.parseDouble(priceStr.replace("$", ""));
        
        return new Object[]{itemId, itemName, price};
    }

    /**
     * Refresh menu items.
     */
    public void refresh() {
        loadMenuItems();
    }
}
