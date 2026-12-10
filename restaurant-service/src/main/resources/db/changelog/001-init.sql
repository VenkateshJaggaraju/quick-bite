--liquibase formatted sql
--changeset quickbite:001-restaurants
CREATE TABLE restaurants (
  id BIGSERIAL PRIMARY KEY,
  owner_id BIGINT NOT NULL,
  name VARCHAR(150) NOT NULL,
  cuisine VARCHAR(80),
  address VARCHAR(300),
  latitude DOUBLE PRECISION,
  longitude DOUBLE PRECISION,
  image_url VARCHAR(500),
  open BOOLEAN NOT NULL DEFAULT FALSE,
  approval_status VARCHAR(20) NOT NULL,
  rejection_reason VARCHAR(255),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_restaurants_owner ON restaurants(owner_id);
CREATE INDEX idx_restaurants_geo ON restaurants(latitude, longitude);
