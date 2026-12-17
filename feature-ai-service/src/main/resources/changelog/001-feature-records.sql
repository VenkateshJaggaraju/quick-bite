CREATE TABLE IF NOT EXISTS quickchaat_feature_records (
    id varchar(36) PRIMARY KEY,
    feature_type varchar(40) NOT NULL,
    owner_id varchar(120) NOT NULL,
    payload text NOT NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_feature_type ON quickchaat_feature_records (feature_type);
CREATE INDEX IF NOT EXISTS idx_feature_owner ON quickchaat_feature_records (owner_id);
CREATE INDEX IF NOT EXISTS idx_feature_type_owner_created
    ON quickchaat_feature_records (feature_type, owner_id, created_at DESC);
