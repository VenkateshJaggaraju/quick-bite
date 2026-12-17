package com.quickchaat.featureservice.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("feature_records")
@CompoundIndex(name = "feature_owner_created_idx", def = "{'featureType': 1, 'ownerId': 1, 'createdAt': -1}")
public class FeatureRecord {
    @Id
    private String id;
    private String featureType;
    private String ownerId;
    private String payload;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public FeatureRecord() {
    }

    public FeatureRecord(String featureType, String ownerId, String payload) {
        this.featureType = featureType;
        this.ownerId = ownerId;
        this.payload = payload;
    }

    public void touch() {
        updatedAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getFeatureType() {
        return featureType;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setPayload(String payload) {
        this.payload = payload;
        touch();
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }
}
