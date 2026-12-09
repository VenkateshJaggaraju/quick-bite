--liquibase formatted sql
--changeset quickbite:003-oauth-identities
ALTER TABLE users ALTER COLUMN password_hash DROP NOT NULL;

CREATE TABLE oauth_identities (
    id BIGSERIAL PRIMARY KEY,
    provider VARCHAR(30) NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
            CONSTRAINT uk_oauth_provider_subject UNIQUE(provider, provider_subject)
);

CREATE INDEX idx_oauth_identities_user_id ON oauth_identities(user_id);