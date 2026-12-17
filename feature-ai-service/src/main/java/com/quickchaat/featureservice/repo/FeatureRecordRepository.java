package com.quickchaat.featureservice.repo;

import com.quickchaat.featureservice.model.FeatureRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FeatureRecordRepository extends MongoRepository<FeatureRecord, String> {
    List<FeatureRecord> findByFeatureTypeAndOwnerIdOrderByCreatedAtDesc(String featureType, String ownerId);

    java.util.Optional<FeatureRecord> findByIdAndFeatureTypeAndOwnerId(String id, String featureType, String ownerId);
}
