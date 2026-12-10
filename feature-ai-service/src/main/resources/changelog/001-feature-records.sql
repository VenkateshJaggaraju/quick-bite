CREATE TABLE quickbite_feature_records (
    id varchar(36) PRIMARY KEY,
    feature_type varchar(40) NOT NULL,
    owner_id varchar(120) NOT NULL,
    payload text NOT NULL,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL
);

CREATE INDEX idx_feature_type ON quickbite_feature_records (feature_type);
CREATE INDEX idx_feature_owner ON quickbite_feature_records (owner_id);
CREATE INDEX idx_feature_type_owner_created
    ON quickbite_feature_records (feature_type, owner_id, created_at DESC);
