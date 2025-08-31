-- ============================================
-- Table: Invoices
-- Purpose: Stores invoice records for completed orders
-- Features: Auto-increment ID, payment tracking, automatic timestamps
-- Payment Status: Paid, Unpaid
-- Usage: Financial tracking and sales reporting
-- ============================================

CREATE TABLE Invoices (
    invoice_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id NUMBER UNIQUE,
    issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    payment_status VARCHAR2(10) DEFAULT 'Unpaid' CHECK (payment_status IN ('Paid', 'Unpaid')),
    payment_method VARCHAR2(50)
);

ALTER TABLE Invoices ADD CONSTRAINT fk_invoice_order FOREIGN KEY (order_id) REFERENCES Orders(order_id);
