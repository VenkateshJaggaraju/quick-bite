package com.quickchaat.featureservice.service;

import java.util.Map;

public interface FeatureOperationsService {
    Map<String, Object> recommend(Map<String, Object> input);

    Map<String, Object> quote(Map<String, Object> input);

    Map<String, Object> forecast(Map<String, Object> input, String role);

    Map<String, Object> optimizeDelivery(Map<String, Object> input, String role);
}
