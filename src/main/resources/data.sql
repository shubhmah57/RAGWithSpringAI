INSERT INTO orders (
    order_id, customer_name, product_name, quantity, unit_price, currency,
    status, shipping_city, placed_at
) VALUES
    (1001, 'Avery Morgan', 'Wireless Noise-Cancelling Headphones', 1, 129.99, 'USD',
     'SHIPPED', 'Seattle', '2026-12-12T10:15:00Z'),
    (1002, 'Jordan Lee', 'USB-C Laptop Dock', 2, 79.50, 'USD',
     'PROCESSING', 'Austin', '2026-12-13T14:30:00Z'),
    (1003, 'Casey Patel', 'Mechanical Keyboard', 1, 94.00, 'USD',
     'DELIVERED', 'Chicago', '2026-12-10T09:05:00Z'),
    (1004, 'Riley Chen', '4K Computer Monitor', 2, 249.00, 'USD',
     'CANCELLED', 'Portland', '2026-12-14T16:45:00Z'),
    (1005, 'Taylor Brooks', 'Ergonomic Office Chair', 1, 319.95, 'USD',
     'SHIPPED', 'Denver', '2026-12-11T12:20:00Z')
ON CONFLICT (order_id) DO UPDATE SET
    customer_name = EXCLUDED.customer_name,
    product_name = EXCLUDED.product_name,
    quantity = EXCLUDED.quantity,
    unit_price = EXCLUDED.unit_price,
    currency = EXCLUDED.currency,
    status = EXCLUDED.status,
    shipping_city = EXCLUDED.shipping_city,
    placed_at = EXCLUDED.placed_at;
