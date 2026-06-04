-- ============================================================
-- DDL-скрипт инициализации БД: Платформа недвижимости
-- PostgreSQL 18+
-- ============================================================

-- Создать схему (опционально)
CREATE SCHEMA IF NOT EXISTS realestate;
SET search_path TO public;

-- ===== ENUM-типы =====
CREATE TYPE user_role AS ENUM ('BUYER', 'SELLER', 'ADMIN');
CREATE TYPE property_type AS ENUM ('APARTMENT', 'HOUSE', 'LAND');
CREATE TYPE viewing_status AS ENUM ('REQUESTED', 'CONFIRMED', 'REJECTED', 'COMPLETED', 'CANCELED');
CREATE TYPE transaction_status AS ENUM ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED');

-- ===== ТАБЛИЦА ПОЛЬЗОВАТЕЛЕЙ =====
-- ON DELETE: пользователи не удаляются (деактивация через is_blocked/is_active)
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name   VARCHAR(255) NOT NULL,
    phone       VARCHAR(20),
    role        user_role NOT NULL DEFAULT 'BUYER',
    avatar_url  TEXT,
    is_blocked  BOOLEAN NOT NULL DEFAULT FALSE,
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

-- ===== ТАБЛИЦА ОБЪЯВЛЕНИЙ =====
-- ON DELETE RESTRICT для seller_id: нельзя удалить продавца с активными объявлениями
-- photo_urls хранится как TEXT (JSON-массив URL через разделитель либо JSON)
CREATE TABLE IF NOT EXISTS properties (
    id           BIGSERIAL PRIMARY KEY,
    seller_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    title        VARCHAR(512) NOT NULL,
    description  TEXT,
    property_type property_type NOT NULL,
    city         VARCHAR(255) NOT NULL,
    address      VARCHAR(512) NOT NULL,
    area         NUMERIC(10, 2) NOT NULL CHECK (area > 0),
    price        NUMERIC(15, 2) NOT NULL CHECK (price > 0),
    currency     VARCHAR(3) NOT NULL DEFAULT 'BYN',
    rooms        INTEGER CHECK (rooms >= 0),
    floor        INTEGER,
    total_floors INTEGER,
    -- Массив URL фотографий (хранится как JSON-строка, максимум 5)
    photo_urls   TEXT,
    is_active    BOOLEAN NOT NULL DEFAULT TRUE,
    is_sold      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    -- Поисковый вектор для полнотекстового поиска
    search_vector TSVECTOR GENERATED ALWAYS AS (
        to_tsvector('russian', COALESCE(title, '') || ' ' || COALESCE(description, '') || ' ' || COALESCE(city, ''))
    ) STORED
);

-- Индекс для FTS
CREATE INDEX IF NOT EXISTS idx_properties_search ON properties USING GIN (search_vector);
-- Индекс для фильтрации
CREATE INDEX IF NOT EXISTS idx_properties_city ON properties (city);
CREATE INDEX IF NOT EXISTS idx_properties_type ON properties (property_type);
CREATE INDEX IF NOT EXISTS idx_properties_price ON properties (price);
CREATE INDEX IF NOT EXISTS idx_properties_active ON properties (is_active, is_sold);

-- ===== ТАБЛИЦА ИЗБРАННОГО =====
-- ON DELETE CASCADE: при удалении пользователя или объявления — удалить избранное
CREATE TABLE IF NOT EXISTS favorites (
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    property_id BIGINT NOT NULL REFERENCES properties(id) ON DELETE CASCADE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, property_id)
);

-- ===== ТАБЛИЦА БРОНИРОВАНИЙ ПРОСМОТРОВ =====
-- ON DELETE RESTRICT: нельзя удалить объявление или покупателя с активным бронированием
CREATE TABLE IF NOT EXISTS viewing_requests (
    id                 BIGSERIAL PRIMARY KEY,
    property_id        BIGINT NOT NULL REFERENCES properties(id) ON DELETE RESTRICT,
    buyer_id           BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    preferred_datetime TIMESTAMP WITH TIME ZONE NOT NULL,
    status             viewing_status NOT NULL DEFAULT 'REQUESTED',
    seller_comment     TEXT,
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_viewing_property ON viewing_requests (property_id);
CREATE INDEX IF NOT EXISTS idx_viewing_buyer ON viewing_requests (buyer_id);

-- ===== ТАБЛИЦА СДЕЛОК =====
-- ON DELETE RESTRICT: сделки — юридически значимые записи, нельзя каскадно удалять
CREATE TABLE IF NOT EXISTS transactions (
    id            BIGSERIAL PRIMARY KEY,
    property_id   BIGINT NOT NULL REFERENCES properties(id) ON DELETE RESTRICT,
    buyer_id      BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    offered_price NUMERIC(15, 2) NOT NULL CHECK (offered_price > 0),
    message       TEXT,
    status        transaction_status NOT NULL DEFAULT 'PENDING',
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_transactions_property ON transactions (property_id);
CREATE INDEX IF NOT EXISTS idx_transactions_buyer ON transactions (buyer_id);

-- ===== ЖУРНАЛ АУДИТА =====
-- ON DELETE SET NULL: при удалении пользователя запись остаётся (user_id = null)
CREATE TABLE IF NOT EXISTS audit_log (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id   BIGINT,
    old_value   TEXT,
    new_value   TEXT,
    timestamp   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_user ON audit_log (user_id);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON audit_log (entity_type, entity_id);

-- ===== ТРИГГЕР: обновление updated_at для properties =====
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_properties_updated_at
    BEFORE UPDATE ON properties
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE OR REPLACE TRIGGER trg_transactions_updated_at
    BEFORE UPDATE ON transactions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ===== НАЧАЛЬНЫЕ ДАННЫЕ: администратор по умолчанию =====
-- Пароль: Admin@123 (BCrypt 10 раундов)
INSERT INTO users (email, password_hash, full_name, phone, role)
VALUES ('admin@realestate.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lihO',
        'Администратор системы', '+375-00-000-0000', 'ADMIN')
ON CONFLICT (email) DO NOTHING;
