-- ============================================
-- Table: Menu_Items
-- Purpose: Stores restaurant menu items with pricing and availability
-- Features: Auto-increment ID, unique item names, availability status
-- Availability: 1 = available, 0 = not available
-- ============================================

CREATE TABLE Menu_Items (
    item_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR2(100) UNIQUE NOT NULL,
    description VARCHAR2(4000),
    price NUMBER(10, 2) NOT NULL,
    availability_status NUMBER(1) DEFAULT 1
);
