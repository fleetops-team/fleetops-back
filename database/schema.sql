-- ============================================================
-- FleetOps - Database Schema
-- PostgreSQL
-- ============================================================

-- =========================
-- ROLES
-- =========================
CREATE TABLE roles (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

-- =========================
-- USERS
-- =========================
CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role_id BIGINT NOT NULL,
                       active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT fk_user_role
                           FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- =========================
-- CUSTOMERS
-- =========================
CREATE TABLE customers (
                           id BIGSERIAL PRIMARY KEY,
                           name VARCHAR(150) NOT NULL,
                           email VARCHAR(150),
                           phone VARCHAR(30),
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =========================
-- ADDRESSES
-- =========================
CREATE TABLE addresses (
                           id BIGSERIAL PRIMARY KEY,
                           customer_id BIGINT NOT NULL,
                           street VARCHAR(255) NOT NULL,
                           city VARCHAR(100) NOT NULL,
                           postal_code VARCHAR(20),
                           country VARCHAR(100) NOT NULL,
                           latitude DOUBLE PRECISION,
                           longitude DOUBLE PRECISION,

                           CONSTRAINT fk_address_customer
                               FOREIGN KEY (customer_id) REFERENCES customers(id)
                                   ON DELETE CASCADE
);

-- =========================
-- ORDERS
-- =========================
CREATE TABLE orders (
                        id BIGSERIAL PRIMARY KEY,
                        customer_id BIGINT NOT NULL,
                        status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                        order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        total_weight DECIMAL(10,2) NOT NULL DEFAULT 0,

                        CONSTRAINT fk_order_customer
                            FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- =========================
-- ORDER ITEMS
-- =========================
CREATE TABLE order_items (
                             id BIGSERIAL PRIMARY KEY,
                             order_id BIGINT NOT NULL,
                             product_name VARCHAR(150) NOT NULL,
                             quantity INTEGER NOT NULL CHECK (quantity > 0),
                             weight DECIMAL(10,2) NOT NULL CHECK (weight >= 0),

                             CONSTRAINT fk_order_item_order
                                 FOREIGN KEY (order_id) REFERENCES orders(id)
                                     ON DELETE CASCADE
);

-- =========================
-- VEHICLES
-- =========================
CREATE TABLE vehicles (
                          id BIGSERIAL PRIMARY KEY,
                          registration_number VARCHAR(50) NOT NULL UNIQUE,
                          model VARCHAR(100),
                          capacity_kg DECIMAL(10,2) NOT NULL,
                          status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
                          active BOOLEAN NOT NULL DEFAULT TRUE
);

-- =========================
-- DRIVERS
-- Driver is a business resource for now.
-- No FleetOps user account required.
-- =========================
CREATE TABLE drivers (
                         id BIGSERIAL PRIMARY KEY,
                         first_name VARCHAR(100) NOT NULL,
                         last_name VARCHAR(100) NOT NULL,
                         phone VARCHAR(30),
                         license_number VARCHAR(100) NOT NULL UNIQUE,
                         available BOOLEAN NOT NULL DEFAULT TRUE,
                         active BOOLEAN NOT NULL DEFAULT TRUE
);

-- =========================
-- DELIVERIES
-- =========================
CREATE TABLE deliveries (
                            id BIGSERIAL PRIMARY KEY,
                            order_id BIGINT NOT NULL UNIQUE,
                            delivery_address_id BIGINT NOT NULL,
                            driver_id BIGINT,
                            vehicle_id BIGINT,
                            status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                            planned_date DATE,
                            time_window_start TIME,
                            time_window_end TIME,
                            delivered_at TIMESTAMP,

                            CONSTRAINT fk_delivery_order
                                FOREIGN KEY (order_id) REFERENCES orders(id),

                            CONSTRAINT fk_delivery_address
                                FOREIGN KEY (delivery_address_id) REFERENCES addresses(id),

                            CONSTRAINT fk_delivery_driver
                                FOREIGN KEY (driver_id) REFERENCES drivers(id),

                            CONSTRAINT fk_delivery_vehicle
                                FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
);

-- =========================
-- ROUTES
-- =========================
CREATE TABLE routes (
                        id BIGSERIAL PRIMARY KEY,
                        route_date DATE NOT NULL,
                        vehicle_id BIGINT,
                        driver_id BIGINT,
                        status VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
                        total_distance_km DECIMAL(10,2),
                        estimated_duration_minutes INTEGER,

                        CONSTRAINT fk_route_vehicle
                            FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),

                        CONSTRAINT fk_route_driver
                            FOREIGN KEY (driver_id) REFERENCES drivers(id)
);

-- =========================
-- ROUTE STOPS
-- =========================
CREATE TABLE route_stops (
                             id BIGSERIAL PRIMARY KEY,
                             route_id BIGINT NOT NULL,
                             delivery_id BIGINT NOT NULL UNIQUE,
                             stop_order INTEGER NOT NULL CHECK (stop_order > 0),
                             estimated_arrival TIME,

                             CONSTRAINT fk_route_stop_route
                                 FOREIGN KEY (route_id) REFERENCES routes(id)
                                     ON DELETE CASCADE,

                             CONSTRAINT fk_route_stop_delivery
                                 FOREIGN KEY (delivery_id) REFERENCES deliveries(id),

                             CONSTRAINT uq_route_stop_order
                                 UNIQUE (route_id, stop_order)
);

-- =========================
-- INCIDENTS
-- =========================
CREATE TABLE incidents (
                           id BIGSERIAL PRIMARY KEY,
                           route_id BIGINT,
                           type VARCHAR(50) NOT NULL,
                           description TEXT NOT NULL,
                           status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           resolved_at TIMESTAMP,

                           CONSTRAINT fk_incident_route
                               FOREIGN KEY (route_id) REFERENCES routes(id)
);