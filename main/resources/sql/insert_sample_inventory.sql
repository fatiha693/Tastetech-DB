-- Sample ingredients for restaurant
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Chicken Breast', 20, 'pcs', 5);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Tomato', 50, 'pcs', 10);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Cheese', 10, 'kg', 2);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Lettuce', 30, 'pcs', 5);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Beef Patty', 15, 'pcs', 5);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Burger Bun', 40, 'pcs', 10);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Egg', 60, 'pcs', 10);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Potato', 100, 'pcs', 20);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Onion', 40, 'pcs', 10);
INSERT INTO Ingredients (name, current_quantity, unit_of_measurement, minimum_threshold) VALUES ('Fish Fillet', 12, 'pcs', 3);
-- Add more as needed

-- Sample linking table for menu items and ingredients
-- Each menu item requires certain ingredients
-- Menu_Item_Ingredients table already exists in schema
-- Example links
INSERT INTO Menu_Item_Ingredients VALUES (1, 1, 1);
INSERT INTO Menu_Item_Ingredients VALUES (1, 2, 2);
INSERT INTO Menu_Item_Ingredients VALUES (2, 5, 1);
INSERT INTO Menu_Item_Ingredients VALUES (2, 6, 1);
INSERT INTO Menu_Item_Ingredients VALUES (2, 3, 0.1);
-- Add more links as needed
