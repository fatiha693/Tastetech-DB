-- ============================================
-- Table: Customers
-- Purpose: Stores customer information for order tracking
-- Features: Auto-increment ID, customer contact details
-- Usage: Links to orders for invoice generation and sales reports
-- ============================================

CREATE TABLE Customers (
    customer_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    phone_number VARCHAR2(15)
);
