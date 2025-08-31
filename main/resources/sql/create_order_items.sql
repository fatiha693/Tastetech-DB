-- ============================================
-- Table: Order_Items
-- Purpose: Stores individual items within each order
-- Features: Composite primary key, quantity and pricing per item
-- Relationships: Links Orders to Menu_Items (many-to-many)
-- Usage: Tracks what items were ordered and at what price
-- ============================================

CREATE TABLE Order_Items (
    order_id NUMBER,
    item_id NUMBER,
    quantity NUMBER NOT NULL,
    price_per_unit NUMBER(10, 2) NOT NULL,
    PRIMARY KEY (order_id, item_id)
);

ALTER TABLE Order_Items ADD CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE;
ALTER TABLE Order_Items ADD CONSTRAINT fk_oi_item FOREIGN KEY (item_id) REFERENCES Menu_Items(item_id);
