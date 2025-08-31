package ui;

import util.UserSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainMenuFrame extends JFrame {
    private UserSession session;
    private JButton menuManagementBtn;
    private JButton inventoryManagementBtn;
    private JButton orderManagementBtn;
    private JButton salesReportBtn;
    private JButton userManagementBtn;
    
    public MainMenuFrame() {
        session = UserSession.getInstance();
        initializeUI();
        setupRoleBasedAccess();
    }

    private void initializeUI() {
        setTitle("Restaurant Management System - Main Menu");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Create main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        
        // Header panel with user info
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("Restaurant Management System");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel userLabel = new JLabel("Welcome, " + session.getUsername() + " (" + session.getRole() + ")");
        userLabel.setFont(UIConstants.DEFAULT_FONT);
        userLabel.setHorizontalAlignment(JLabel.RIGHT);
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(userLabel, BorderLayout.EAST);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 150, 50, 150));
        buttonPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        
        // Create buttons
        menuManagementBtn = new JButton("Menu Management");
        inventoryManagementBtn = new JButton("Inventory Management");
        orderManagementBtn = new JButton("Order Management");
        salesReportBtn = new JButton("Sales Reports");
        userManagementBtn = new JButton("User Management");
        
        // Style buttons
        styleButton(menuManagementBtn);
        styleButton(inventoryManagementBtn);
        styleButton(orderManagementBtn);
        styleButton(salesReportBtn);
        styleButton(userManagementBtn);
        
        // Add action listeners
        menuManagementBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MenuManagementFrame().setVisible(true);
            }
        });
        
        inventoryManagementBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new InventoryManagementFrame().setVisible(true);
            }
        });
        
        orderManagementBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new OrderFrame().setVisible(true);
            }
        });
        
        salesReportBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SalesReportFrame().setVisible(true);
            }
        });
        
        userManagementBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new UserManagementFrame().setVisible(true);
            }
        });
        
        // Add buttons to panel
        buttonPanel.add(menuManagementBtn);
        buttonPanel.add(inventoryManagementBtn);
        buttonPanel.add(orderManagementBtn);
        buttonPanel.add(salesReportBtn);
        buttonPanel.add(userManagementBtn);
        
        // Logout panel
        JPanel logoutPanel = new JPanel();
        logoutPanel.setBackground(UIConstants.BACKGROUND_COLOR);
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(UIConstants.DEFAULT_FONT);
        logoutBtn.setBackground(Color.RED);
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });
        logoutPanel.add(logoutBtn);
        
        // Add panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(logoutPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void setupRoleBasedAccess() {
        // Role-based access control
        if (session.isManager()) {
            // Managers have access to all features
            menuManagementBtn.setEnabled(true);
            inventoryManagementBtn.setEnabled(true);
            orderManagementBtn.setEnabled(true);
            salesReportBtn.setEnabled(true);
            userManagementBtn.setEnabled(true);
            
        } else if (session.isChef()) {
            // Chefs can manage menu and view inventory
            menuManagementBtn.setEnabled(true);
            inventoryManagementBtn.setEnabled(true);
            orderManagementBtn.setEnabled(false);
            salesReportBtn.setEnabled(false);
            userManagementBtn.setEnabled(false);
            orderManagementBtn.setToolTipText("Access denied: Chef role cannot manage orders");
            salesReportBtn.setToolTipText("Access denied: Chef role cannot view sales reports");
            userManagementBtn.setToolTipText("Access denied: Only Managers can manage users");
            orderManagementBtn.setBackground(Color.GRAY);
            salesReportBtn.setBackground(Color.GRAY);
            userManagementBtn.setBackground(Color.GRAY);
            
        } else if (session.isWaiter()) {
            // Waiters can only manage orders
            menuManagementBtn.setEnabled(false);
            inventoryManagementBtn.setEnabled(false);
            orderManagementBtn.setEnabled(true);
            salesReportBtn.setEnabled(false);
            userManagementBtn.setEnabled(false);
            menuManagementBtn.setToolTipText("Access denied: Waiter role cannot manage menu");
            inventoryManagementBtn.setToolTipText("Access denied: Waiter role cannot manage inventory");
            salesReportBtn.setToolTipText("Access denied: Waiter role cannot view sales reports");
            userManagementBtn.setToolTipText("Access denied: Only Managers can manage users");
            menuManagementBtn.setBackground(Color.GRAY);
            inventoryManagementBtn.setBackground(Color.GRAY);
            salesReportBtn.setBackground(Color.GRAY);
            userManagementBtn.setBackground(Color.GRAY);
            
        } else {
            // Unknown role - disable all
            menuManagementBtn.setEnabled(false);
            inventoryManagementBtn.setEnabled(false);
            orderManagementBtn.setEnabled(false);
            userManagementBtn.setEnabled(false);
            menuManagementBtn.setBackground(Color.GRAY);
            inventoryManagementBtn.setBackground(Color.GRAY);
            orderManagementBtn.setBackground(Color.GRAY);
            userManagementBtn.setBackground(Color.GRAY);
        }
    }
    
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            session.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
    
    private void styleButton(JButton button) {
        button.setFont(UIConstants.DEFAULT_FONT);
        button.setBackground(UIConstants.BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(300, 60));
    }
}
