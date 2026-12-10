--liquibase formatted sql
--changeset quickbite:001-inventory
CREATE TABLE inventory_items (
  menu_item_id BIGINT PRIMARY KEY,
  restaurant_id BIGINT NOT NULL,
  quantity INT NOT NULL CHECK (quantity >= 0),
  reserved INT NOT NULL DEFAULT 0 CHECK (reserved >= 0),
  low_stock_threshold INT NOT NULL DEFAULT 5,
  version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_inv_restaurant ON inventory_items(restaurant_id);
CREATE TABLE reservations (
  id UUID PRIMARY KEY,
  order_id UUID NOT NULL UNIQUE,
  status VARCHAR(20) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE reservation_lines (
  id BIGSERIAL PRIMARY KEY,
  reservation_id UUID NOT NULL REFERENCES reservations(id),
  menu_item_id BIGINT NOT NULL,
  quantity INT NOT NULL
);
