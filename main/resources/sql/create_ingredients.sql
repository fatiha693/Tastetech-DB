-- ============================================
-- Table: Ingredients
-- Purpose: Stores inventory of ingredients used for menu items
-- Features: Auto-increment ID, quantity tracking, minimum threshold alerts
-- Units: Supports various units of measurement (kg, liters, pieces, etc.)
-- ============================================

CREATE TABLE Ingredients (
    ingredient_id NUMBER GENERATED ALWAYS AS IDENTITY (START WITH 1 INCREMENT BY 1) PRIMARY KEY,
    name VARCHAR2(100) UNIQUE NOT NULL,
    current_quantity NUMBER DEFAULT 0 NOT NULL,
    unit_of_measurement VARCHAR2(20) NOT NULL,
    minimum_threshold NUMBER DEFAULT 0 NOT NULL
);
