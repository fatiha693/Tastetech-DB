-- ============================================
-- Table: Users
-- Purpose: Stores restaurant employee login credentials and roles
-- Features: Auto-increment ID, unique username, role validation
-- Roles: Manager, Chef, Waiter
-- ============================================

CREATE TABLE Users (
    user_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR2(50) UNIQUE NOT NULL,
    password VARCHAR2(255) NOT NULL,
    role VARCHAR2(20) CHECK (role IN ('Manager', 'Chef', 'Waiter')) NOT NULL
);
