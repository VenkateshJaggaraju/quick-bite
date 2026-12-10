--liquibase formatted sql
--changeset quickbite:001-menu
CREATE TABLE categories (
  id BIGSERIAL PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  name VARCHAR(100) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  UNIQUE (restaurant_id, name)
);
CREATE TABLE menu_items (
  id BIGSERIAL PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  category_id BIGINT REFERENCES categories(id),
  name VARCHAR(150) NOT NULL,
  description VARCHAR(500),
  price NUMERIC(10,2) NOT NULL CHECK (price >= 0),
  available BOOLEAN NOT NULL DEFAULT TRUE,
  image_url VARCHAR(500)
);
CREATE INDEX idx_items_restaurant ON menu_items(restaurant_id);
