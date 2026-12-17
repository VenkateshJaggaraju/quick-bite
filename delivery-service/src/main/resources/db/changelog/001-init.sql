--liquibase formatted sql
--changeset quickchaat:001-delivery
CREATE TABLE IF NOT EXISTS delivery_partners (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  name VARCHAR(120),
  vehicle_type VARCHAR(30) NOT NULL,
  phone VARCHAR(20),
  available BOOLEAN NOT NULL DEFAULT FALSE,
  latitude DOUBLE PRECISION,
  longitude DOUBLE PRECISION,
  location_updated_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS deliveries (
  id BIGSERIAL PRIMARY KEY,
  order_id UUID NOT NULL UNIQUE,
  restaurant_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  partner_id BIGINT REFERENCES delivery_partners(id),
  declined_partner_id BIGINT,
  status VARCHAR(20) NOT NULL,
  pickup_address VARCHAR(300),
  drop_address VARCHAR(500),
  pickup_lat DOUBLE PRECISION,
  pickup_lng DOUBLE PRECISION,
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_deliveries_partner ON deliveries(partner_id, status);
CREATE INDEX IF NOT EXISTS idx_deliveries_status ON deliveries(status);
