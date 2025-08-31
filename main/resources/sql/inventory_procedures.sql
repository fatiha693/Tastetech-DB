-- Stored procedure: Deduct inventory when an order is placed
CREATE OR REPLACE PROCEDURE deduct_ingredient_quantity(
    p_menu_item_id IN NUMBER,
    p_order_quantity IN NUMBER
) AS
BEGIN
    FOR r IN (SELECT ingredient_id, quantity_required FROM Menu_Item_Ingredients WHERE item_id = p_menu_item_id) LOOP
        UPDATE Ingredients
        SET current_quantity = current_quantity - (r.quantity_required * p_order_quantity)
        WHERE ingredient_id = r.ingredient_id;
    END LOOP;
END deduct_ingredient_quantity;
/

-- Stored procedure: Generate invoice for an order
CREATE OR REPLACE PROCEDURE generate_invoice(
    p_order_id IN NUMBER,
    p_invoice_text OUT CLOB
) AS
    v_customer_name VARCHAR2(100);
    v_order_date TIMESTAMP;
    v_total_amount NUMBER(10,2);
    v_item_line VARCHAR2(500);
BEGIN
    -- Get order header information
    SELECT c.name, o.order_date, o.total_amount
    INTO v_customer_name, v_order_date, v_total_amount
    FROM Orders o
    JOIN Customers c ON o.customer_id = c.customer_id
    WHERE o.order_id = p_order_id;
    
    -- Build invoice text
    p_invoice_text := '========== RESTAURANT INVOICE ==========';
    p_invoice_text := p_invoice_text || CHR(10) || 'Order ID: ' || p_order_id;
    p_invoice_text := p_invoice_text || CHR(10) || 'Customer: ' || v_customer_name;
    p_invoice_text := p_invoice_text || CHR(10) || 'Date: ' || TO_CHAR(v_order_date, 'DD-MON-YYYY HH24:MI');
    p_invoice_text := p_invoice_text || CHR(10) || CHR(10) || 'ITEMS ORDERED:';
    p_invoice_text := p_invoice_text || CHR(10) || '----------------------------------------';
    
    -- Add order items
    FOR item_rec IN (
        SELECT mi.name, oi.quantity, oi.price_per_unit, (oi.quantity * oi.price_per_unit) AS subtotal
        FROM Order_Items oi
        JOIN Menu_Items mi ON oi.item_id = mi.item_id
        WHERE oi.order_id = p_order_id
    ) LOOP
        v_item_line := item_rec.name || ' x' || item_rec.quantity || ' @ $' || item_rec.price_per_unit || ' = $' || item_rec.subtotal;
        p_invoice_text := p_invoice_text || CHR(10) || v_item_line;
    END LOOP;
    
    -- Add total
    p_invoice_text := p_invoice_text || CHR(10) || '----------------------------------------';
    p_invoice_text := p_invoice_text || CHR(10) || 'TOTAL: $' || v_total_amount;
    p_invoice_text := p_invoice_text || CHR(10) || CHR(10) || 'Thank you for your business!';
    p_invoice_text := p_invoice_text || CHR(10) || '========================================';
    
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        p_invoice_text := 'Error: Order not found';
    WHEN OTHERS THEN
        p_invoice_text := 'Error generating invoice: ' || SQLERRM;
END generate_invoice;
/
