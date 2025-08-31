-- Sample trigger: Automatically update item availability when quantity changes
CREATE OR REPLACE TRIGGER trg_update_inventory_availability
AFTER UPDATE OF quantity ON Inventory_Items
FOR EACH ROW
BEGIN
    IF :NEW.quantity <= 0 THEN
        UPDATE Menu_Items SET availability_status = 0 WHERE name = :NEW.name;
    ELSE
        UPDATE Menu_Items SET availability_status = 1 WHERE name = :NEW.name;
    END IF;
END;
/

-- Sample stored procedure: Deduct inventory on order
CREATE OR REPLACE PROCEDURE deduct_inventory(p_item_id IN NUMBER, p_quantity IN NUMBER) AS
BEGIN
    UPDATE Inventory_Items SET quantity = quantity - p_quantity WHERE item_id = p_item_id;
END deduct_inventory;
/
