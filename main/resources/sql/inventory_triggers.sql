-- Trigger: Update menu item availability when ingredient quantity changes
CREATE OR REPLACE TRIGGER trg_update_menu_availability
AFTER UPDATE OF current_quantity ON Ingredients
FOR EACH ROW
DECLARE
    CURSOR c_menu IS
        SELECT item_id FROM Menu_Item_Ingredients WHERE ingredient_id = :NEW.ingredient_id;
BEGIN
    FOR r IN c_menu LOOP
        -- If any ingredient for a menu item is zero, set menu item unavailable
        IF :NEW.current_quantity = 0 THEN
            UPDATE Menu_Items SET availability_status = 0 WHERE item_id = r.item_id;
        ELSE
            -- Check if all required ingredients are available
            DECLARE
                v_unavailable NUMBER := 0;
                CURSOR c_ing IS
                    SELECT i.current_quantity, m.quantity_required
                    FROM Menu_Item_Ingredients m
                    JOIN Ingredients i ON m.ingredient_id = i.ingredient_id
                    WHERE m.item_id = r.item_id;
            BEGIN
                FOR ing IN c_ing LOOP
                    IF ing.current_quantity < ing.quantity_required THEN
                        v_unavailable := 1;
                    END IF;
                END LOOP;
                IF v_unavailable = 1 THEN
                    UPDATE Menu_Items SET availability_status = 0 WHERE item_id = r.item_id;
                ELSE
                    UPDATE Menu_Items SET availability_status = 1 WHERE item_id = r.item_id;
                END IF;
            END;
        END IF;
    END LOOP;
END;
/
