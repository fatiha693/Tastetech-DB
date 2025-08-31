-- ============================================
-- Table: Menu_Item_Ingredients
-- Purpose: Junction table linking menu items to their required ingredients
-- Features: Composite primary key, cascade delete, quantity requirements
-- Relationships: Menu_Items (1:N) and Ingredients (1:N)
-- ============================================

CREATE TABLE Menu_Item_Ingredients (
    item_id NUMBER,
    ingredient_id NUMBER,
    quantity_required NUMBER NOT NULL,
    PRIMARY KEY (item_id, ingredient_id)
);

ALTER TABLE Menu_Item_Ingredients ADD CONSTRAINT fk_mii_item FOREIGN KEY (item_id) REFERENCES Menu_Items(item_id) ON DELETE CASCADE;
ALTER TABLE Menu_Item_Ingredients ADD CONSTRAINT fk_mii_ingredient FOREIGN KEY (ingredient_id) REFERENCES Ingredients(ingredient_id) ON DELETE CASCADE;
