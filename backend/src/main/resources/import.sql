-- Bereiche und Tische
INSERT INTO restaurant.area (id, name, smoking_allowed) VALUES
                                                            (1, 'Terrasse', true),
                                                            (2, 'Gastraum', false);

INSERT INTO restaurant.restaurant_table (id, table_number, seats, area_id) VALUES
                                                                               (1, 1, 2, 2),
                                                                               (2, 2, 4, 2),
                                                                               (3, 3, 6, 1);

-- Personen, Kunde, Mitarbeiter
INSERT INTO restaurant.person (id, first_name, last_name, email, phone) VALUES
                                                                            (1, 'Anna', 'Huber', 'anna.huber@example.com', NULL),
                                                                            (2, 'Max', 'Mustermann', 'max.mustermann@example.com', NULL);

INSERT INTO restaurant.customer (id, loyalty_points, registered_since) VALUES
    (1, 120, '2025-03-01');

INSERT INTO restaurant.employee (id, hire_date, hourly_wage, role) VALUES
    (2, '2024-01-15', 15.00, 'WAITER');

-- Reservierung
INSERT INTO restaurant.reservation (id, customer_id, table_id, reserved_from, reserved_to, party_size, status) VALUES
    (1, 1, 2, '2026-12-01 19:00:00', '2026-12-01 21:00:00', 3, 'CONFIRMED');

-- Speisekarte
INSERT INTO restaurant.menu_category (id, name) VALUES
    (1, 'Hauptspeisen');

INSERT INTO restaurant.menu_item (id, name, price, available, category_id) VALUES
                                                                               (1, 'Tafelspitz', 18.50, true, 1),
                                                                               (2, 'Wiener Schnitzel', 21.00, true, 1);

-- Bestellung mit Position
INSERT INTO restaurant.orders (id, table_id, waiter_id, customer_id, created_at, status) VALUES
    (1, 2, 2, 1, '2026-12-01 19:10:00', 'OPEN');

INSERT INTO restaurant.order_item (order_id, menu_item_id, quantity, unit_price, note) VALUES
    (1, 1, 2, 18.50, NULL);

-- Sequenzen auf den höchsten vorhandenen Wert setzen
SELECT setval(pg_get_serial_sequence('restaurant.area', 'id'), (SELECT max(id) FROM restaurant.area));
SELECT setval(pg_get_serial_sequence('restaurant.restaurant_table', 'id'), (SELECT max(id) FROM restaurant.restaurant_table));
SELECT setval(pg_get_serial_sequence('restaurant.person', 'id'), (SELECT max(id) FROM restaurant.person));
SELECT setval(pg_get_serial_sequence('restaurant.reservation', 'id'), (SELECT max(id) FROM restaurant.reservation));
SELECT setval(pg_get_serial_sequence('restaurant.menu_category', 'id'), (SELECT max(id) FROM restaurant.menu_category));
SELECT setval(pg_get_serial_sequence('restaurant.menu_item', 'id'), (SELECT max(id) FROM restaurant.menu_item));
SELECT setval(pg_get_serial_sequence('restaurant.orders', 'id'), (SELECT max(id) FROM restaurant.orders));