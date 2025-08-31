// File: src/db/DBInitializer.java
package db;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class DBInitializer {

    // Individual table creation scripts
    private static final String[] TABLE_SCRIPTS = {
        "sql/create_users.sql",
        "sql/create_ingredients.sql",
        "sql/create_menu_items.sql",
        "sql/create_menu_item_ingredients.sql",
        "sql/create_customers.sql",
        "sql/create_orders.sql",
        "sql/create_order_items.sql",
        "sql/create_invoices.sql"
    };
    
    // Triggers and procedures
    private static final String SCRIPT_TRIGGERS = "sql/inventory_triggers.sql";
    private static final String SCRIPT_PROCEDURES = "sql/inventory_procedures.sql";

    /**
     * Checks if at least one table exists → assumes schema is initialized
     */
    public static boolean isTableExists(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (java.sql.ResultSet rs = meta.getTables(null, null, tableName.toUpperCase(), new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    /**
     * Runs SQL script from file
     */
    private static void executeSQLScript(Connection conn, String resourcePath) throws SQLException, IOException {
        StringBuilder sql = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new java.io.InputStreamReader(
                DBInitializer.class.getClassLoader().getResourceAsStream(resourcePath)))) {
            if (br == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) continue;
                sql.append(line).append(" ");
            }
        }

        // Execute each statement individually instead of batching
        String[] statements = sql.toString().split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String stmtStr : statements) {
                stmtStr = stmtStr.trim();
                if (!stmtStr.isEmpty()) {
                    System.out.println("Executing SQL: " + stmtStr);
                    stmt.execute(stmtStr);
                }
            }
        }
    }

    /**
     * Drops all tables for clean testing (create-drop option)
     */
    public static void dropAllTables() {
        System.out.println("Dropping all tables for clean initialization...");
        String[] dropStatements = {
            "DROP TABLE Order_Items CASCADE CONSTRAINTS",
            "DROP TABLE Orders CASCADE CONSTRAINTS",
            "DROP TABLE Invoices CASCADE CONSTRAINTS",
            "DROP TABLE Customers CASCADE CONSTRAINTS",
            "DROP TABLE Menu_Item_Ingredients CASCADE CONSTRAINTS",
            "DROP TABLE Menu_Items CASCADE CONSTRAINTS",
            "DROP TABLE Ingredients CASCADE CONSTRAINTS",
            "DROP TABLE Users CASCADE CONSTRAINTS"
        };
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement()) {
            for (String sql : dropStatements) {
                try {
                    stmt.execute(sql);
                    System.out.println("Dropped: " + sql);
                } catch (Exception e) {
                    System.out.println("Skip drop (may not exist): " + sql);
                }
            }
        } catch (Exception e) {
            System.out.println("Error dropping tables: " + e.getMessage());
        }
    }

    /**
     * Initializes the database: creates tables, triggers, procedures
     * @param dropFirst If true, drops all tables before creating (create-drop)
     */
    public static void initialize(boolean dropFirst) {
        System.out.println("Starting database initialization...");
        if (dropFirst) {
            dropAllTables();
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // Create tables step by step
            String[] tableNames = {"Users", "Ingredients", "Menu_Items", "Menu_Item_Ingredients", "Customers", "Orders", "Order_Items", "Invoices"};
            
            for (int i = 0; i < TABLE_SCRIPTS.length; i++) {
                String tableName = tableNames[i];
                String script = TABLE_SCRIPTS[i];
                
                System.out.println("\n--- Creating table: " + tableName + " ---");
                
                try {
                    if (isTableExists(conn, tableName)) {
                        System.out.println("✅ Table '" + tableName + "' already exists. Skipping.");
                        continue;
                    }
                    
                    System.out.println("📄 Executing script: " + script);
                    executeSQLScript(conn, script);
                    System.out.println("✅ Table '" + tableName + "' created successfully.");
                    
                } catch (Exception ex) {
                    System.out.println("❌ Error creating table '" + tableName + "': " + ex.getMessage());
                    // Continue to next table
                }
            }
            
            conn.commit();
            System.out.println("\n✅ Database initialization completed!");
            
            // Insert admin users
            insertAdminUsers(conn);
            
            // Insert sample menu data
            insertSampleMenuData(conn);
            
            // Insert sample inventory data
            insertSampleInventoryData(conn);
            
            // Create triggers and procedures
            createTriggers(conn);
            createProcedures(conn);
            
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize database: " + e.getMessage());
        }
    }
    
    private static void createTriggers(Connection conn) {
        System.out.println("\n--- Creating triggers ---");
        try {
            executePLSQLScript(conn, SCRIPT_TRIGGERS);
            System.out.println("✅ Triggers created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating triggers: " + ex.getMessage());
        }
    }
    
    private static void createProcedures(Connection conn) {
        System.out.println("\n--- Creating stored procedures ---");
        try {
            executePLSQLScript(conn, SCRIPT_PROCEDURES);
            System.out.println("✅ Stored procedures created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating procedures: " + ex.getMessage());
        }
    }

    /**
     * Specialized method for executing PL/SQL scripts (triggers, procedures)
     */
    private static void executePLSQLScript(Connection conn, String resourcePath) throws SQLException, IOException {
        StringBuilder sql = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new java.io.InputStreamReader(
                DBInitializer.class.getClassLoader().getResourceAsStream(resourcePath)))) {
            if (br == null) {
                throw new IOException("Resource not found: " + resourcePath);
            }
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue; // Skip empty lines and comments
                }
                sql.append(line).append("\n");
                
                // Execute when we hit the PL/SQL terminator
                if (line.equals("/")) {
                    String sqlToExecute = sql.toString().replace("/", "").trim();
                    if (!sqlToExecute.isEmpty()) {
                        System.out.println("Executing PL/SQL: " + (sqlToExecute.length() > 100 ? 
                            sqlToExecute.substring(0, 100) + "..." : sqlToExecute));
                        try (Statement stmt = conn.createStatement()) {
                            stmt.execute(sqlToExecute);
                        }
                    }
                    sql.setLength(0);
                }
            }
        }
    }
    
    private static void insertAdminUsers(Connection conn) {
        System.out.println("\n--- Creating admin users ---");
        try {
            // Check if admin users already exist
            String checkSql = "SELECT COUNT(*) FROM Users WHERE username IN ('admin1', 'admin2')";
            try (java.sql.Statement stmt = conn.createStatement();
                 java.sql.ResultSet rs = stmt.executeQuery(checkSql)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("⚠️ Admin users already exist. Skipping.");
                    return;
                }
            }
            
            executeSQLScript(conn, "sql/insert_admin_users.sql");
            System.out.println("✅ Admin users created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating admin users: " + ex.getMessage());
        }
    }
    
    private static void insertSampleMenuData(Connection conn) {
        System.out.println("\n--- Creating sample menu data ---");
        try {
            // Check if menu items already exist
            String checkSql = "SELECT COUNT(*) FROM Menu_Items";
            try (java.sql.Statement stmt = conn.createStatement();
                 java.sql.ResultSet rs = stmt.executeQuery(checkSql)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("⚠️ Menu items already exist. Skipping.");
                    return;
                }
            }
            
            executeSQLScript(conn, "sql/insert_sample_menu.sql");
            System.out.println("✅ Sample menu data created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating sample menu data: " + ex.getMessage());
        }
    }
    
    private static void insertSampleInventoryData(Connection conn) {
        System.out.println("\n--- Creating sample inventory data ---");
        try {
            // Check if ingredients already exist
            String checkSql = "SELECT COUNT(*) FROM Ingredients";
            try (java.sql.Statement stmt = conn.createStatement();
                 java.sql.ResultSet rs = stmt.executeQuery(checkSql)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("⚠️ Ingredients already exist. Skipping.");
                    return;
                }
            }
            executeSQLScript(conn, "sql/insert_sample_inventory.sql");
            System.out.println("✅ Sample inventory data created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating sample inventory data: " + ex.getMessage());
        }
    }

    private static void createInventoryTriggers(Connection conn) {
        System.out.println("\n--- Creating inventory triggers ---");
        try {
            executeSQLScript(conn, "sql/inventory_triggers.sql");
            System.out.println("✅ Inventory triggers created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating inventory triggers: " + ex.getMessage());
        }
    }

    private static void createInventoryProcedures(Connection conn) {
        System.out.println("\n--- Creating inventory stored procedures ---");
        try {
            executeSQLScript(conn, "sql/inventory_procedures.sql");
            System.out.println("✅ Inventory procedures created successfully.");
        } catch (Exception ex) {
            System.out.println("❌ Error creating inventory procedures: " + ex.getMessage());
        }
    }
}