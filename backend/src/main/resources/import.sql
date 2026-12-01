-- Bereiche und Tische
INSERT INTO restaurant.area (id, name, smoking_allowed) VALUES
                                                            (1, 'Terrasse', true),
                                                            (2, 'Gastraum', false),
                                                            (3, 'Wintergarten', false),
                                                            (4, 'Lounge', true);

INSERT INTO restaurant.restaurant_table (id, table_number, seats, area_id) VALUES
                                                                               (1, 1, 2, 2),
                                                                               (2, 2, 4, 2),
                                                                               (3, 3, 6, 1),
                                                                               (4, 4, 4, 1),
                                                                               (5, 5, 2, 3),
                                                                               (6, 6, 8, 3),
                                                                               (7, 7, 4, 4),
                                                                               (8, 8, 2, 2);

-- Personen, Kunden, Mitarbeiter
INSERT INTO restaurant.person (id, first_name, last_name, email, phone) VALUES
                                                                            (1, 'Anna', 'Huber', 'anna.huber@example.com', '+43 664 1112233'),
                                                                            (2, 'Max', 'Mustermann', 'max.mustermann@example.com', '+43 664 9876543'),
                                                                            (3, 'Lukas', 'Gruber', 'lukas.gruber@example.com', '+43 660 2233445'),
                                                                            (4, 'Sophie', 'Bauer', 'sophie.bauer@example.com', '+43 676 5544332'),
                                                                            (5, 'David', 'Wagner', 'david.wagner@example.com', '+43 650 7788990'),
                                                                            (6, 'Elena', 'Pichler', 'elena.pichler@example.com', '+43 664 3344556'),
                                                                            (7, 'Tobias', 'Steiner', 'tobias.steiner@example.com', '+43 676 9988776'),
                                                                            (8, 'Laura', 'Mair', 'laura.mair@example.com', '+43 660 1122448');

INSERT INTO restaurant.customer (id, loyalty_points, registered_since) VALUES
                                                                           (1, 120, '2025-03-01'),
                                                                           (3, 45, '2025-06-15'),
                                                                           (4, 310, '2024-11-20'),
                                                                           (5, 10, '2026-01-10'),
                                                                           (6, 185, '2025-08-05');

INSERT INTO restaurant.employee (id, hire_date, hourly_wage, role) VALUES
                                                                       (2, '2024-01-15', 15.00, 'WAITER'),
                                                                       (7, '2023-09-01', 16.50, 'WAITER'),
                                                                       (8, '2022-05-10', 22.00, 'MANAGER');

-- Reservierungen
INSERT INTO restaurant.reservation (id, customer_id, table_id, reserved_from, reserved_to, party_size, status) VALUES
                                                                                                                   (1, 1, 2, '2026-11-30 19:00:00', '2026-11-30 21:00:00', 3, 'CONFIRMED'),
                                                                                                                   (2, 3, 4, '2026-11-30 18:30:00', '2026-11-30 20:30:00', 4, 'CONFIRMED'),
                                                                                                                   (3, 4, 6, '2026-11-30 20:00:00', '2026-11-30 22:30:00', 7, 'CONFIRMED'),
                                                                                                                   (4, 5, 1, '2026-12-01 12:00:00', '2026-12-01 13:30:00', 2, 'CONFIRMED'),
                                                                                                                   (5, 6, 5, '2026-12-01 19:30:00', '2026-12-01 21:30:00', 2, 'CANCELLED');

-- Speisekarte
INSERT INTO restaurant.menu_category (id, name) VALUES
                                                    (1, 'Hauptspeisen'),
                                                    (2, 'Vorspeisen'),
                                                    (3, 'Desserts'),
                                                    (4, 'Getränke');

INSERT INTO restaurant.menu_item (id, name, price, available, category_id) VALUES
                                                                               (1, 'Tafelspitz', 18.50, true, 1),
                                                                               (2, 'Wiener Schnitzel', 21.00, true, 1),
                                                                               (3, 'Käsespätzle mit Röstzwiebeln', 14.90, true, 1),
                                                                               (4, 'Zwiebelrostbraten', 23.50, true, 1),
                                                                               (5, 'Frittatensuppe', 5.20, true, 2),
                                                                               (6, 'Rindercarpaccio', 11.80, true, 2),
                                                                               (7, 'Kaiserschmarrn mit Zwetschkenröster', 10.50, true, 3),
                                                                               (8, 'Apfelstrudel mit Vanillesauce', 6.90, true, 3),
                                                                               (9, 'Almdudler 0,33l', 3.80, true, 4),
                                                                               (10, 'Stiegl Goldbräu 0,5l', 4.90, true, 4),
                                                                               (11, 'Grüner Veltliner 0,25l', 5.40, true, 4),
                                                                               (12, 'Espresso', 2.90, false, 4);

-- Bestellungen mit Positionen
INSERT INTO restaurant.orders (id, table_id, waiter_id, customer_id, created_at, status) VALUES
                                                                                             (1, 2, 2, 1, '2026-11-30 19:10:00', 'OPEN'),
                                                                                             (2, 4, 7, 3, '2026-11-30 18:45:00', 'OPEN'),
                                                                                             (3, 1, 2, 4, '2026-11-30 17:30:00', 'PAID'),
                                                                                             (4, 5, 7, NULL, '2026-11-30 19:25:00', 'OPEN');

INSERT INTO restaurant.order_item (order_id, menu_item_id, quantity, unit_price, note) VALUES
                                                                                           (1, 1, 2, 18.50, NULL),
                                                                                           (1, 9, 2, 3.80, 'Mit Zitrone'),
                                                                                           (2, 2, 2, 21.00, 'Ohne Preiselbeeren'),
                                                                                           (2, 5, 2, 5.20, NULL),
                                                                                           (2, 10, 3, 4.90, NULL),
                                                                                           (3, 4, 1, 23.50, 'Medium gebraten'),
                                                                                           (3, 7, 1, 10.50, NULL),
                                                                                           (3, 11, 2, 5.40, NULL),
                                                                                           (4, 3, 2, 14.90, NULL),
                                                                                           (4, 8, 1, 6.90, 'Warm servieren');

-- Sequenzen auf den höchsten vorhandenen Wert setzen
SELECT setval(pg_get_serial_sequence('restaurant.area', 'id'), (SELECT max(id) FROM restaurant.area));
SELECT setval(pg_get_serial_sequence('restaurant.restaurant_table', 'id'), (SELECT max(id) FROM restaurant.restaurant_table));
SELECT setval(pg_get_serial_sequence('restaurant.person', 'id'), (SELECT max(id) FROM restaurant.person));
SELECT setval(pg_get_serial_sequence('restaurant.reservation', 'id'), (SELECT max(id) FROM restaurant.reservation));
SELECT setval(pg_get_serial_sequence('restaurant.menu_category', 'id'), (SELECT max(id) FROM restaurant.menu_category));
SELECT setval(pg_get_serial_sequence('restaurant.menu_item', 'id'), (SELECT max(id) FROM restaurant.menu_item));
SELECT setval(pg_get_serial_sequence('restaurant.orders', 'id'), (SELECT max(id) FROM restaurant.orders));
