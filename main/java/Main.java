import db.DBInitializer;
import ui.LoginFrame;

import javax.swing.*;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Step 1: Initialize DB
            // Pass 'false' for normal initialization, 'true' for create-drop testing
            DBInitializer.initialize(false);

            // Step 2: Proceed to login UI
             new LoginFrame().setVisible(true);
        });
    }
}