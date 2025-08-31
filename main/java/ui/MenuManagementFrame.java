package ui;

import dao.MenuItemDAO;
import ui.AddMenuItemDialog;
import ui.EditMenuItemDialog;
import util.UserSession;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MenuManagementFrame extends JFrame {
    private UserSession session;
    private MenuItemDAO menuItemDAO;
    
    // UI Components
    private JTable menuTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JButton addButton, editButton, deleteButton, refreshButton;
    
    public MenuManagementFrame() {
        session = UserSession.getInstance();
        menuItemDAO = new MenuItemDAO();
        initializeUI();
        loadMenuItems();
        setupRoleBasedAccess();
    }
    
    private void initializeUI() {
        setTitle("Menu Management");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        
        // Search and filter panel
        JPanel searchPanel = createSearchPanel();
        
        // Table panel
        JPanel tablePanel = createTablePanel();
        
        // Button panel
        JPanel buttonPanel = createButtonPanel();
        
        // Assemble panels
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIConstants.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("Menu Management");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        
        JLabel userLabel = new JLabel("User: " + session.getUsername() + " (" + session.getRole() + ")");
        userLabel.setFont(UIConstants.SMALL_FONT);
        
        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(userLabel, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(UIConstants.BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createTitledBorder("Search & Filter"));
        
        // Search field
        panel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchField.setFont(UIConstants.DEFAULT_FONT);
        panel.add(searchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.setFont(UIConstants.DEFAULT_FONT);
        searchButton.addActionListener(e -> performSearch());
        panel.add(searchButton);
        
        // Category filter
        panel.add(Box.createHorizontalStrut(20));
        panel.add(new JLabel("Filter:"));
        categoryFilter = new JComboBox<>();
        categoryFilter.addItem("All Items");
        categoryFilter.addItem("Available Only");
        categoryFilter.addItem("Unavailable Only");
        categoryFilter.setFont(UIConstants.DEFAULT_FONT);
        categoryFilter.addActionListener(e -> performFilter());
        panel.add(categoryFilter);
        
        // Refresh button
        panel.add(Box.createHorizontalStrut(10));
        refreshButton = new JButton("Show All");
        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        refreshButton.addActionListener(e -> loadMenuItems());
        panel.add(refreshButton);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Menu Items"));
        
        // Create table model
        String[] columnNames = {"ID", "Name", "Description", "Price", "Availability"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        // Create table
        menuTable = new JTable(tableModel);
        menuTable.setFont(UIConstants.DEFAULT_FONT);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        
        // Set column widths
        menuTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        menuTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Name
        menuTable.getColumnModel().getColumn(2).setPreferredWidth(300); // Description
        menuTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Price
        menuTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Availability
        
        JScrollPane scrollPane = new JScrollPane(menuTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBackground(UIConstants.BACKGROUND_COLOR);
        
        // Add button
        addButton = new JButton("Add Menu Item");
        addButton.setFont(UIConstants.DEFAULT_FONT);
        addButton.setBackground(UIConstants.BUTTON_COLOR);
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> showAddDialog());
        
        // Edit button
        editButton = new JButton("Edit Item");
        editButton.setFont(UIConstants.DEFAULT_FONT);
        editButton.setBackground(UIConstants.BUTTON_COLOR);
        editButton.setForeground(Color.WHITE);
        editButton.addActionListener(e -> showEditDialog());
        
        // Delete button
        deleteButton = new JButton("Delete Item");
        deleteButton.setFont(UIConstants.DEFAULT_FONT);
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteSelectedItem());
        
        // Close button
        JButton closeButton = new JButton("Close");
        closeButton.setFont(UIConstants.DEFAULT_FONT);
        closeButton.addActionListener(e -> dispose());
        
        panel.add(addButton);
        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(closeButton);
        
        return panel;
    }
    
    private void setupRoleBasedAccess() {
        // Only managers and chefs can modify menu items
        boolean canModify = session.isManager() || session.isChef();
        
        addButton.setEnabled(canModify);
        editButton.setEnabled(canModify);
        deleteButton.setEnabled(canModify);
        
        if (!canModify) {
            addButton.setToolTipText("Access denied: Only Managers and Chefs can modify menu");
            editButton.setToolTipText("Access denied: Only Managers and Chefs can modify menu");
            deleteButton.setToolTipText("Access denied: Only Managers and Chefs can modify menu");
        }
    }
    
    private void loadMenuItems() {
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Load all menu items
        List<MenuItemDAO.MenuItem> menuItems = menuItemDAO.getAllMenuItems();
        
        for (MenuItemDAO.MenuItem item : menuItems) {
            Object[] rowData = {
                item.itemId,
                item.name,
                item.description,
                String.format("$%.2f", item.price),
                item.availability
            };
            tableModel.addRow(rowData);
        }
        
        // No categories to load in current table structure
        
        setStatusText("Loaded " + menuItems.size() + " menu items");
    }
    
    private void performSearch() {
        String searchTerm = searchField.getText().trim();
        
        if (searchTerm.isEmpty()) {
            loadMenuItems();
            return;
        }
        
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Search menu items
        List<MenuItemDAO.MenuItem> menuItems = menuItemDAO.searchMenuItems(searchTerm);
        
        for (MenuItemDAO.MenuItem item : menuItems) {
            Object[] rowData = {
                item.itemId,
                item.name,
                item.description,
                String.format("$%.2f", item.price),
                item.availability
            };
            tableModel.addRow(rowData);
        }
        
        setStatusText("Found " + menuItems.size() + " items matching '" + searchTerm + "'");
    }
    
    private void performFilter() {
        String selectedFilter = (String) categoryFilter.getSelectedItem();
        
        if (selectedFilter == null || selectedFilter.equals("All Items")) {
            loadMenuItems();
            return;
        }
        
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Filter by availability
        List<MenuItemDAO.MenuItem> menuItems;
        if (selectedFilter.equals("Available Only")) {
            menuItems = menuItemDAO.filterByAvailability(true);
        } else if (selectedFilter.equals("Unavailable Only")) {
            menuItems = menuItemDAO.filterByAvailability(false);
        } else {
            menuItems = menuItemDAO.getAllMenuItems();
        }
        
        for (MenuItemDAO.MenuItem item : menuItems) {
            Object[] rowData = {
                item.itemId,
                item.name,
                item.description,
                String.format("$%.2f", item.price),
                item.availability
            };
            tableModel.addRow(rowData);
        }
        
        setStatusText("Showing " + menuItems.size() + " items filtered by '" + selectedFilter + "'");
    }
    
    /**
     * Shows the dialog to add a new menu item.
     * If the item is added, refreshes the table.
     */
    private void showAddDialog() {
        AddMenuItemDialog dialog = new AddMenuItemDialog(this);
        dialog.setVisible(true);
        if (dialog.isItemAdded()) {
            loadMenuItems();
        }
    }
    
    /**
     * Shows the dialog to edit the selected menu item.
     * If the item is updated, refreshes the table.
     */
    private void showEditDialog() {
        // Get the selected row in the table
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a menu item to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Get item data from table
        int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);
        String description = (String) tableModel.getValueAt(selectedRow, 2);
        String priceStr = (String) tableModel.getValueAt(selectedRow, 3);
        String availability = (String) tableModel.getValueAt(selectedRow, 4);
        double price = 0.0;
        try {
            price = Double.parseDouble(priceStr.replace("$", ""));
        } catch (NumberFormatException ex) {
            // fallback: set to 0
        }
        // Create a MenuItem object
        MenuItemDAO.MenuItem item = new MenuItemDAO.MenuItem(itemId, name, description, price, availability);
        // Show the edit dialog
        EditMenuItemDialog dialog = new EditMenuItemDialog(this, item);
        dialog.setVisible(true);
        // If the item was updated, refresh the table
        if (dialog.isItemUpdated()) {
            loadMenuItems();
        }
    }
    
    /**
     * Deletes the selected menu item from the table and database.
     * Shows confirmation dialog before deletion and user feedback after.
     */
    private void deleteSelectedItem() {
        // Get the selected row in the table
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            // No row selected, show warning
            JOptionPane.showMessageDialog(this, "Please select a menu item to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // Get item name for confirmation
        String itemName = (String) tableModel.getValueAt(selectedRow, 1);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete '" + itemName + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            // Get item ID and delete using DAO
            int itemId = (Integer) tableModel.getValueAt(selectedRow, 0);
            boolean deleted = menuItemDAO.deleteMenuItem(itemId);
            if (deleted) {
                // Show success message and refresh table
                JOptionPane.showMessageDialog(this, "Menu item deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadMenuItems();
            } else {
                // Show error message
                JOptionPane.showMessageDialog(this, "Failed to delete menu item.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void setStatusText(String text) {
        // Simple status display in title bar for now
        setTitle("Menu Management - " + text);
    }
}
