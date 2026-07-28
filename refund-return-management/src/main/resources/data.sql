INSERT INTO orders
(customer_id, order_date, delivered_date, total_amount, status)
VALUES
(101,
CURRENT_TIMESTAMP,
CURRENT_TIMESTAMP,
1000.00,
'DELIVERED');

INSERT INTO order_items
(order_id, product_id, product_name, quantity, unit_price)
VALUES
(1,
201,
'Laptop',
1,
1000.00);