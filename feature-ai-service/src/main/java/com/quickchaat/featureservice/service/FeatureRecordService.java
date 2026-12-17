package com.quickchaat.featureservice.service;

import java.util.List;
import java.util.Map;

public interface FeatureRecordService {
    List<Map<String, Object>> list(String type, String owner);

    Map<String, Object> create(String type, String owner, Map<String, Object> data);

    Map<String, Object> update(String type, String id, String owner, Map<String, Object> data);

    void delete(String type, String id, String owner);
}
