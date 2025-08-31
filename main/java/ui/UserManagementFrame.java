package ui;

import dao.UserDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Simple user management frame - student-friendly design.
 * Allows creating new users in the system.
 */
public class UserManagementFrame extends JFrame {
    private UserDAO userDAO;
    
    // Simple form components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private JButton createUserButton;
    private JButton cancelButton;

    /**
     * Constructor - simple setup.
     */
    public UserManagementFrame() {
        userDAO = new UserDAO();
        setupFrame();
        createComponents();
        setupLayout();
    }

    /**
     * Basic frame setup.
     */
    private void setupFrame() {
        setTitle("User Management - Create New User");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * Create form components.
     */
    private void createComponents() {
        // Input fields
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        
        // Style input fields
        styleTextField(usernameField);
        styleTextField(passwordField);
        styleTextField(confirmPasswordField);
        
        // Role selection
        String[] roles = {"Manager", "Chef", "Waiter"};
        roleComboBox = new JComboBox<>(roles);
        roleComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        roleComboBox.setBackground(Color.WHITE);
        
        // Buttons
        createUserButton = new JButton("Create User");
        cancelButton = new JButton("Cancel");
        
        // Style buttons with appropriate colors
        styleButton(createUserButton, new Color(46, 125, 50), Color.WHITE); // Green for create
        styleButton(cancelButton, new Color(158, 158, 158), Color.WHITE); // Gray for cancel
        
        // Button actions
        createUserButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createUser();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    /**
     * Setup simple layout.
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);
        
        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(confirmPasswordField, gbc);
        
        // Role
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roleComboBox, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(createUserButton);
        buttonPanel.add(cancelButton);
        
        // Add to frame
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Create new user - simple validation and creation.
     */
    private void createUser() {
        // Get input values
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();
        
        // Simple validation
        if (username.isEmpty()) {
            showError("Username is required.");
            return;
        }
        
        if (password.isEmpty()) {
            showError("Password is required.");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return;
        }
        
        if (password.length() < 4) {
            showError("Password must be at least 4 characters long.");
            return;
        }
        
        // Try to create user
        try {
            boolean success = userDAO.createUser(username, password, role);
            
            if (success) {
                JOptionPane.showMessageDialog(this, 
                    "User '" + username + "' created successfully with role: " + role,
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                showError("Failed to create user. Username might already exist.");
            }
            
        } catch (Exception e) {
            showError("Error creating user: " + e.getMessage());
        }
    }

    /**
     * Show error message.
     */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Clear the form after successful creation.
     */
    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        roleComboBox.setSelectedIndex(0);
        usernameField.requestFocus();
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
    
    /**
     * Style text field for consistent appearance.
     */
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }
}
