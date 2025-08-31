# Restaurant Management App: Triggers & Procedures Documentation

## Purpose
This document explains the Oracle triggers and stored procedures used to link inventory (ingredients) and menu item availability in the Restaurant Management App.

---

## Triggers
### 1. `trg_update_menu_availability`
- **Location:** `inventory_triggers.sql`
- **Purpose:** Automatically updates the `availability_status` of menu items when ingredient quantities change.
- **Logic:**
  - If any ingredient's `current_quantity` becomes 0, all menu items using that ingredient are set to unavailable (`availability_status = 0`).
  - When restocked, the trigger checks if all required ingredients for a menu item are available in sufficient quantity. If so, the menu item is set to available (`availability_status = 1`), otherwise remains unavailable.
- **Usage:**
  - No manual invocation needed. Trigger fires after any update to `Ingredients.current_quantity`.

---

## Procedures
### 1. `deduct_ingredient_quantity`
- **Location:** `inventory_procedures.sql`
- **Purpose:** Deducts ingredient quantities when a menu item is ordered.
- **Logic:**
  - Accepts a menu item ID and quantity ordered.
  - Deducts the required amount of each ingredient from inventory.
  - Can be called from application code after a successful order.
- **Usage:**
  - Call from Java after order placement:
    ```sql
    EXEC deduct_ingredient_quantity(<item_id>, <order_quantity>);
    ```

---

## How to Use
- **Initialization:**
  - Triggers and procedures are created during DB setup by running the respective SQL scripts.
- **Testing:**
  - Update ingredient quantities and observe menu item availability changes.
  - Place orders and verify inventory deduction.

---

## Notes
- Triggers ensure menu items are only available when all required ingredients are in stock.
- Procedures help maintain inventory integrity after sales.
- For students: Review the SQL scripts for examples and logic.

---

## References
- `inventory_triggers.sql`: Contains all triggers for inventory/menu linkage.
- `inventory_procedures.sql`: Contains procedures for inventory deduction.

---

For further questions, contact your instructor or refer to the SQL scripts in the `resources/sql/` folder.
