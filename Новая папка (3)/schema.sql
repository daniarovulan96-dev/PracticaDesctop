-- ============================================================
-- База данных: Магазин оптики (optics_shop)
-- Выполните скрипт целиком в MySQL Workbench или CLI
-- ============================================================

DROP DATABASE IF EXISTS optics_shop;

CREATE DATABASE optics_shop
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE optics_shop;

-- ------------------------------------------------------------
-- users
-- ------------------------------------------------------------
CREATE TABLE users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    fullname VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(64)  NOT NULL,
    role     VARCHAR(10)  NOT NULL DEFAULT 'USER',
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

-- ------------------------------------------------------------
-- products
-- ------------------------------------------------------------
CREATE TABLE products (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(200) NOT NULL,
    frame_type  VARCHAR(50)  NOT NULL,
    coating     VARCHAR(50)  NOT NULL,
    lens_type   VARCHAR(50)  NOT NULL,
    description VARCHAR(500),
    price       DOUBLE       NOT NULL,
    stock       INT          NOT NULL DEFAULT 0,
    is_new      BOOLEAN      NOT NULL DEFAULT FALSE,
    discount    DOUBLE       NOT NULL DEFAULT 0,
    image       LONGBLOB
);

-- ------------------------------------------------------------
-- orders
-- ------------------------------------------------------------
CREATE TABLE orders (
    id                   INT AUTO_INCREMENT PRIMARY KEY,
    user_id              INT    NOT NULL,
    product_id           INT    NOT NULL,
    frame_price          DOUBLE NOT NULL,
    coating_price        DOUBLE NOT NULL,
    lens_price           DOUBLE NOT NULL,
    master_service_price DOUBLE NOT NULL DEFAULT 0,
    total_price          DOUBLE NOT NULL,
    created_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status               VARCHAR(30) NOT NULL DEFAULT 'Новый',
    customer_name        VARCHAR(100),
    customer_email       VARCHAR(100),
    customer_phone       VARCHAR(30),
    customer_address     VARCHAR(255),
    customer_comment     VARCHAR(500),
    payment_method       VARCHAR(50),
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_orders_product
        FOREIGN KEY (product_id) REFERENCES products (id)
);

-- ------------------------------------------------------------
-- audit_log
-- ------------------------------------------------------------
CREATE TABLE audit_log (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT,
    action    VARCHAR(100) NOT NULL,
    `timestamp` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    result    VARCHAR(255) NOT NULL,
    CONSTRAINT fk_audit_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

-- ------------------------------------------------------------
-- Начальные данные
-- ------------------------------------------------------------

-- Пароль admin123 (SHA-256)
INSERT INTO users (fullname, email, password, role) VALUES
('Администратор', 'admin@optic.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN');

INSERT INTO products (name, frame_type, coating, lens_type, description, price, stock, is_new, discount) VALUES
('Ray-Ban Classic',  'Авиатор',   'Антиблик',    'Однофокальные', 'Классическая оправа авиатор',       4500.00, 15, TRUE,  0),
('Oakley Sport',     'Спорт',     'Без покрытия','Прогрессивные', 'Спортивная лёгкая оправа',         5200.00, 10, FALSE, 5),
('Vogue Elegant',    'Кошачий глаз','Синий фильтр','Бифокальные', 'Элегантная женская оправа',        3800.00, 20, TRUE,  10);
