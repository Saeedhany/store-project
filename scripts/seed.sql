-- Small, repeatable sample dataset for local development.
-- Safe to run multiple times: existing names are skipped.

INSERT INTO categories (name)
VALUES
    ('Monitors'),
    ('Keyboards')
ON CONFLICT (name) DO NOTHING;

INSERT INTO suppliers (name, phone, city)
VALUES
    ('Cairo Office Supplies', '01012345678', 'Cairo'),
    ('Alex Tech Store', '01123456789', 'Alexandria')
ON CONFLICT (name) DO NOTHING;

INSERT INTO products (name, price, stock, category_id, supplier_id)
SELECT
    sample.name,
    sample.price,
    sample.stock,
    categories.id,
    suppliers.id
FROM (
    VALUES
        ('Dell 24-inch Monitor', 6500, 5, 'Monitors', 'Cairo Office Supplies'),
        ('HP Mechanical Keyboard', 1800, 12, 'Keyboards', 'Alex Tech Store'),
        ('Samsung 27-inch Monitor', 9200, 3, 'Monitors', 'Alex Tech Store')
) AS sample(name, price, stock, category_name, supplier_name)
JOIN categories ON categories.name = sample.category_name
JOIN suppliers ON suppliers.name = sample.supplier_name
ON CONFLICT (name) DO NOTHING;
