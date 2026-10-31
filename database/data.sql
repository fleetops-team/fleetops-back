-- ============================================================
-- FleetOps - Initial Test Data
-- PostgreSQL
-- ============================================================

-- =========================
-- ROLES
-- =========================
INSERT INTO roles (name) VALUES
                             ('ADMIN'),
                             ('LOGISTICS_MANAGER'),
                             ('DRIVER');


-- =========================
-- USERS
-- =========================
INSERT INTO users (first_name, last_name, email, password, role_id)
VALUES
    ('Admin', 'FleetOps', 'admin@fleetops.com',
     '$2a$10$olg3xdKnC5E9YnKg4BExwuM8IwmIsYIyHnrZyqb/31GcGB90jJhdm', 1),
    ('Sophie', 'Martin', 'sophie.martin@fleetops.com',
     '$2a$10$GORu610xnyWmjM3ImQ0XAusSQjnJLPN.bmTune3/dfz8YUL8C4ayS', 2);


-- =========================
-- CUSTOMERS
-- =========================
INSERT INTO customers (name, email, phone)
VALUES
    ('Carrefour Paris', 'contact@carrefour-paris.fr', '0145000001'),
    ('Pharmacie Centrale', 'contact@pharmacie-centrale.fr', '0145000002'),
    ('TechStore Paris', 'contact@techstore.fr', '0145000003');


-- =========================
-- ADDRESSES
-- =========================
INSERT INTO addresses
(customer_id, street, city, postal_code, country, latitude, longitude)
VALUES
    (1, '15 Avenue des Champs-Elysees', 'Paris', '75008', 'France', 48.8698, 2.3078),
    (2, '20 Boulevard Saint-Michel', 'Paris', '75005', 'France', 48.8489, 2.3430),
    (3, '10 Rue de Rivoli', 'Paris', '75004', 'France', 48.8557, 2.3608);


-- =========================
-- ORDERS
-- =========================
INSERT INTO orders (customer_id, status, total_weight)
VALUES
    (1, 'CONFIRMED', 120.50),
    (2, 'CONFIRMED', 45.00),
    (3, 'PENDING', 80.25);


-- =========================
-- ORDER ITEMS
-- =========================
INSERT INTO order_items
(order_id, product_name, quantity, weight)
VALUES
    (1, 'Food packages', 10, 120.50),
    (2, 'Medical supplies', 5, 45.00),
    (3, 'Computer equipment', 3, 80.25);


-- =========================
-- VEHICLES
-- =========================
INSERT INTO vehicles
(registration_number, model, capacity_kg, status)
VALUES
    ('AB-123-CD', 'Renault Master', 1500.00, 'AVAILABLE'),
    ('EF-456-GH', 'Mercedes Sprinter', 1200.00, 'AVAILABLE'),
    ('IJ-789-KL', 'Ford Transit', 1000.00, 'MAINTENANCE');


-- =========================
-- DRIVERS
-- =========================
INSERT INTO drivers
(first_name, last_name, phone, license_number, available)
VALUES
    ('Lucas', 'Bernard', '0611111111', 'DRV-001', TRUE),
    ('Emma', 'Robert', '0622222222', 'DRV-002', TRUE),
    ('Hugo', 'Petit', '0633333333', 'DRV-003', FALSE);


-- =========================
-- DELIVERIES
-- =========================
INSERT INTO deliveries
(order_id, delivery_address_id, driver_id, vehicle_id, status, planned_date,
 time_window_start, time_window_end)
VALUES
    (1, 1, 1, 1, 'PLANNED', '2026-10-07', '09:00', '11:00'),
    (2, 2, 2, 2, 'PLANNED', '2026-10-07', '10:00', '12:00'),
    (3, 3, NULL, NULL, 'PENDING', '2026-10-07', '14:00', '16:00');


-- =========================
-- ROUTES
-- =========================
INSERT INTO routes
(route_date, vehicle_id, driver_id, status,
 total_distance_km, estimated_duration_minutes)
VALUES
    ('2026-10-07', 1, 1, 'PLANNED', 18.50, 90);


-- =========================
-- ROUTE STOPS
-- =========================
INSERT INTO route_stops
(route_id, delivery_id, stop_order, estimated_arrival)
VALUES
    (1, 1, 1, '09:30'),
    (1, 2, 2, '10:45');


-- =========================
-- INCIDENTS
-- =========================
INSERT INTO incidents
(route_id, type, description, status)
VALUES
    (1, 'TRAFFIC', 'Heavy traffic detected on the planned route.', 'OPEN');