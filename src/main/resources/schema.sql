-- ============================================================
-- ShopFlow Marketplace — Full Schema (MySQL)
-- Run this from scratch to set up the database
-- ============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE ecommerce_db;

-- ── COLLABORATOR (Seller) ────────────────────────────────────
CREATE TABLE IF NOT EXISTS collaborator (
    collaborator_id BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    password        VARCHAR(255) NOT NULL,
    PRIMARY KEY (collaborator_id)
);

-- ── PRODUCT ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS product (
    product_id      BIGINT       NOT NULL AUTO_INCREMENT,
    product_name    VARCHAR(255) NOT NULL,
    price           DOUBLE       NOT NULL,
    stock_qty       INT          NOT NULL DEFAULT 0,
    collaborator_id BIGINT       NULL,
    PRIMARY KEY (product_id),
    CONSTRAINT fk_product_collaborator FOREIGN KEY (collaborator_id)
        REFERENCES collaborator (collaborator_id)
        ON DELETE SET NULL
);

-- ── CUSTOMER ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS customer (
    customer_id BIGINT       NOT NULL AUTO_INCREMENT,
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    PRIMARY KEY (customer_id)
);

-- ── ORDERS ───────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS orders (
    order_id     BIGINT NOT NULL AUTO_INCREMENT,
    customer_id  BIGINT NOT NULL,
    order_date   DATE   NOT NULL,
    total_amount DOUBLE NOT NULL,
    PRIMARY KEY (order_id),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id)
        REFERENCES customer (customer_id)
);

-- ── ORDER_ITEM ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS order_item (
    item_id    BIGINT NOT NULL AUTO_INCREMENT,
    order_id   BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL,
    PRIMARY KEY (item_id),
    CONSTRAINT fk_orderitem_order   FOREIGN KEY (order_id)   REFERENCES orders  (order_id),
    CONSTRAINT fk_orderitem_product FOREIGN KEY (product_id) REFERENCES product (product_id)
);

-- ── PAYMENT ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS payment (
    payment_id   BIGINT NOT NULL AUTO_INCREMENT,
    order_id     BIGINT NOT NULL,
    amount       DOUBLE NOT NULL,
    payment_date DATE   NOT NULL,
    PRIMARY KEY (payment_id),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders (order_id)
);

-- ── SEED DATA ─────────────────────────────────────────────────
-- Demo collaborators (sellers) — passwords stored plain for simplicity
INSERT INTO collaborator (name, email, phone, password) VALUES
    ('TechZone Store',  'techzone@shop.com',  '9876501001', 'tech123'),
    ('GadgetHub',       'gadgethub@shop.com', '9876502002', 'gadget123'),
    ('HomeComfort',     'homecomfort@shop.com','9876503003', 'home123');

-- Seed products linked to collaborators
-- TechZone (collaborator_id=1)
INSERT INTO product (product_name, price, stock_qty, collaborator_id) VALUES
    ('Wireless Noise-Cancelling Headphones', 2499.00, 15, 1),
    ('Mechanical Gaming Keyboard',           1799.00, 20, 1),
    ('27-inch 4K Monitor',                  18999.00,  8, 1);

-- GadgetHub (collaborator_id=2)
INSERT INTO product (product_name, price, stock_qty, collaborator_id) VALUES
    ('USB-C Hub 7-in-1',          1299.00, 30, 2),
    ('Portable Bluetooth Speaker', 1599.00, 12, 2),
    ('RGB LED Desk Lamp',           649.00, 40, 2);

-- HomeComfort (collaborator_id=3)
INSERT INTO product (product_name, price, stock_qty, collaborator_id) VALUES
    ('Ergonomic Office Chair', 7499.00,  5, 3),
    ('Laptop Stand Adjustable',  899.00, 25, 3);

-- ── MIGRATION NOTE ────────────────────────────────────────────
-- If you already have the old schema (without collaborator),
-- run these ALTER statements instead of the full script above:
--
-- ALTER TABLE product ADD COLUMN collaborator_id BIGINT NULL;
-- ALTER TABLE product ADD CONSTRAINT fk_product_collaborator
--     FOREIGN KEY (collaborator_id) REFERENCES collaborator(collaborator_id) ON DELETE SET NULL;
