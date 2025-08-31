1. DATABASE SCHEMA:
+-------------------+       +-------------------+       +-------------------+
|      Users        |       |    Menu_Items     |       |   Ingredients     |
+-------------------+       +-------------------+       +-------------------+
| user_id (PK)      |       | item_id (PK)      |       | ingredient_id (PK)|
| username          |       | name              |       | name              |
| password          |       | description       |       | current_quantity  |
| role              |       | price             |       | unit_of_measurement|
+-------------------+       | availability_status|       | minimum_threshold |
                            +-------------------+       +-------------------+
                                      |                          |
                                      |                          |
                                      v                          v
                            +-------------------+       +-------------------+
                            | Menu_Item_Ingredients|       |     Customers     |
                            +-------------------+       +-------------------+
                            | item_id (FK)      |       | customer_id (PK)  |
                            | ingredient_id (FK)|       | name              |
                            | quantity_required |       | phone_number      |
                            +-------------------+       +-------------------+
                                      |                          |
                                      |                          |
                                      v                          v
                            +-------------------+       +-------------------+
                            |      Orders       |       |     Invoices      |
                            +-------------------+       +-------------------+
                            | order_id (PK)     |       | invoice_id (PK)   |
                            | customer_id (FK)  |       | order_id (FK)     |
                            | order_date        |       | issue_date        |
                            | total_amount      |       | payment_status    |
                            | status            |       | payment_method    |
                            +-------------------+       +-------------------+
                                      |
                                      |
                                      v
                            +-------------------+
                            |    Order_Items    |
                            +-------------------+
                            | order_id (FK)     |
                            | item_id (FK)      |
                            | quantity          |
                            | price_per_unit    |
                            +-------------------+

2. TRIGGERS (Cases where to use):
+----------------------------------+------------------------------------------+
| TRIGGER NAME                     | WHEN TO FIRE                             |
+----------------------------------+------------------------------------------+
| trg_update_menu_availability     | AFTER UPDATE on Ingredients              |
|                                  | (when current_quantity changes)          |
+----------------------------------+------------------------------------------+
| trg_deduct_ingredients_on_menu   | AFTER INSERT on Menu_Item_Ingredients    |
|                                  | (when new menu item is created)          |
+----------------------------------+------------------------------------------+
| trg_update_inventory_on_order    | AFTER INSERT on Order_Items              |
|                                  | (when order is placed)                   |
+----------------------------------+------------------------------------------+

3. STORED PROCEDURES (Cases where to use):
+----------------------------------+------------------------------------------+
| PROCEDURE NAME                   | PURPOSE                                  |
+----------------------------------+------------------------------------------+
| sp_create_menu_item              | Create new menu item with ingredients    |
|                                  | and update inventory                     |
+----------------------------------+------------------------------------------+
| sp_process_order                 | Process customer order, update inventory |
|                                  | and generate invoice                     |
+----------------------------------+------------------------------------------+
| sp_check_low_ingredients         | Identify ingredients below threshold     |
+----------------------------------+------------------------------------------+
| sp_generate_sales_report         | Generate sales reports for time periods  |
+----------------------------------+------------------------------------------+
| sp_update_menu_item              | Update existing menu item and adjust     |
|                                  | inventory accordingly                    |
+----------------------------------+------------------------------------------+


## Key Relationships:
Menu_Items ↔ Ingredients (Many-to-Many via Menu_Item_Ingredients)
Orders ↔ Menu_Items (Many-to-Many via Order_Items)
Customers → Orders (One-to-Many)
Orders → Invoices (One-to-One)

Menu Creation → Deduct Ingredients → Update Availability
     ↓
Order Placement → Deduct Ingredients → Update Availability → Generate Invoice
     ↓
Inventory Changes → Update Menu Availability