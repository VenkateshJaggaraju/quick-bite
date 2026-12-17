--liquibase formatted sql
--changeset quickchaat:001-orders
CREATE TABLE IF NOT EXISTS orders (
  id UUID PRIMARY KEY,
  customer_id BIGINT NOT NULL,
  restaurant_id BIGINT NOT NULL,
  status VARCHAR(30) NOT NULL,
  total NUMERIC(12,2) NOT NULL,
  delivery_address VARCHAR(500) NOT NULL,
  payment_id UUID,
  reservation_id UUID,
  cancel_reason VARCHAR(255),
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_orders_customer ON orders(customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_restaurant ON orders(restaurant_id, status);
CREATE TABLE IF NOT EXISTS order_items (
  id BIGSERIAL PRIMARY KEY,
  order_id UUID NOT NULL REFERENCES orders(id),
  menu_item_id BIGINT NOT NULL,
  name VARCHAR(200) NOT NULL,
  unit_price NUMERIC(10,2) NOT NULL,
  quantity INT NOT NULL
);
CREATE TABLE IF NOT EXISTS order_status_history (
  id BIGSERIAL PRIMARY KEY,
  order_id UUID NOT NULL REFERENCES orders(id),
  status VARCHAR(30) NOT NULL,
  note VARCHAR(255),
  at TIMESTAMPTZ NOT NULL
);
