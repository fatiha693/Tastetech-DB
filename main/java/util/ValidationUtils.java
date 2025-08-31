package util;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Simple validation utility for form inputs.
 * Student-friendly validation methods.
 */
public class ValidationUtils {

    /**
     * Validates that a text field is not empty.
     * @param text The text to validate
     * @param fieldName The name of the field for error messages
     * @param parent Parent component for error dialog
     * @return true if valid, false otherwise
     */
    public static boolean isNotEmpty(String text, String fieldName, Component parent) {
        if (text == null || text.trim().isEmpty()) {
            showError(fieldName + " cannot be empty.", parent);
            return false;
        }
        return true;
    }

    /**
     * Validates that a number is positive.
     * @param value The number to validate
     * @param fieldName The name of the field for error messages
     * @param parent Parent component for error dialog
     * @return true if valid, false otherwise
     */
    public static boolean isPositiveNumber(double value, String fieldName, Component parent) {
        if (value <= 0) {
            showError(fieldName + " must be a positive number.", parent);
            return false;
        }
        return true;
    }

    /**
     * Validates that a string represents a valid positive number.
     * @param text The text to validate
     * @param fieldName The name of the field for error messages
     * @param parent Parent component for error dialog
     * @return the parsed number if valid, -1 if invalid
     */
    public static double parsePositiveNumber(String text, String fieldName, Component parent) {
        try {
            double value = Double.parseDouble(text.trim());
            if (value <= 0) {
                showError(fieldName + " must be a positive number.", parent);
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            showError(fieldName + " must be a valid number.", parent);
            return -1;
        }
    }

    /**
     * Validates that a string represents a valid positive integer.
     * @param text The text to validate
     * @param fieldName The name of the field for error messages
     * @param parent Parent component for error dialog
     * @return the parsed integer if valid, -1 if invalid
     */
    public static int parsePositiveInteger(String text, String fieldName, Component parent) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value <= 0) {
                showError(fieldName + " must be a positive integer.", parent);
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            showError(fieldName + " must be a valid integer.", parent);
            return -1;
        }
    }

    /**
     * Validates that a phone number is in a reasonable format.
     * @param phone The phone number to validate
     * @param parent Parent component for error dialog
     * @return true if valid (or empty), false otherwise
     */
    public static boolean isValidPhoneNumber(String phone, Component parent) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // Phone is optional
        }
        
        // Remove common phone number characters
        String cleanPhone = phone.replaceAll("[\\s\\-\\(\\)]", "");
        
        // Check if it contains only digits and is reasonable length
        if (!cleanPhone.matches("\\d{7,15}")) {
            showError("Phone number must contain 7-15 digits.", parent);
            return false;
        }
        
        return true;
    }

    /**
     * Validates that a string has a reasonable length.
     * @param text The text to validate
     * @param fieldName The name of the field for error messages
     * @param maxLength Maximum allowed length
     * @param parent Parent component for error dialog
     * @return true if valid, false otherwise
     */
    public static boolean isValidLength(String text, String fieldName, int maxLength, Component parent) {
        if (text != null && text.length() > maxLength) {
            showError(fieldName + " cannot exceed " + maxLength + " characters.", parent);
            return false;
        }
        return true;
    }

    /**
     * Shows an error message dialog.
     * @param message The error message
     * @param parent Parent component for the dialog
     */
    private static void showError(String message, Component parent) {
        JOptionPane.showMessageDialog(parent, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows a confirmation dialog.
     * @param message The confirmation message
     * @param title The dialog title
     * @param parent Parent component for the dialog
     * @return true if user confirmed, false otherwise
     */
    public static boolean showConfirmation(String message, String title, Component parent) {
        int result = JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }
}
