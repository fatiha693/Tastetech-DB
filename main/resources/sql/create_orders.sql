-- ============================================
-- Table: Orders
-- Purpose: Stores order headers with customer and status information
-- Features: Auto-increment ID, automatic timestamp, status tracking
-- Status: Pending, Completed, Cancelled
-- Relationships: Links to Customers and Order_Items
-- ============================================

CREATE TABLE Orders (
    order_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id NUMBER,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount NUMBER(10, 2) DEFAULT 0,
    status VARCHAR2(20) DEFAULT 'Pending' CHECK (status IN ('Pending', 'Completed', 'Cancelled'))
);

ALTER TABLE Orders ADD CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES Customers(customer_id);
