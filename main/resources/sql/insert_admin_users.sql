-- ============================================
-- Data: Admin Users
-- Purpose: Insert default admin users for system access
-- Users: admin1 and admin2 with Manager role
-- Password: admin123 (should be changed in production)
-- Usage: Initial login credentials for restaurant management
-- ============================================

INSERT INTO Users (username, password, role) VALUES ('admin1', 'admin123', 'Manager');
INSERT INTO Users (username, password, role) VALUES ('admin2', 'admin123', 'Manager');
