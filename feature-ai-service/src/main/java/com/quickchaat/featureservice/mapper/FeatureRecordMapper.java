package com.quickchaat.featureservice.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quickchaat.featureservice.model.FeatureRecord;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class FeatureRecordMapper {
    private final ObjectMapper objectMapper;

    public FeatureRecordMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public FeatureRecord toEntity(String type, String owner, Map<String, Object> data) {
        return new FeatureRecord(type, owner, serialize(data));
    }

    public String toPayload(Map<String, Object> data) {
        return serialize(data);
    }

    public Map<String, Object> toView(FeatureRecord record) {
        try {
            Map<String, Object> view = new LinkedHashMap<>(objectMapper.readValue(record.getPayload(), Map.class));
            view.put("id", record.getId());
            view.put("featureType", record.getFeatureType());
            view.put("ownerId", record.getOwnerId());
            view.put("createdAt", record.getCreatedAt().toString());
            view.put("updatedAt", record.getUpdatedAt().toString());
            return view;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Stored feature record is invalid", exception);
        }
    }

    private String serialize(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data == null ? Map.of() : data);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize feature record", exception);
        }
    }
}
