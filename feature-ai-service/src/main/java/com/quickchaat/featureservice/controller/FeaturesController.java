package com.quickchaat.featureservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickchaat.common.common.AuthUser;
import com.quickchaat.featureservice.service.FeatureOperationsService;
import com.quickchaat.featureservice.service.FeatureRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/features")
public class FeaturesController {
    private static final Set<String> FEATURE_TYPES = Set.of(
            "meal-plans", "restaurant-insights", "food-rescue", "group-orders", "delivery-plans");

    @Autowired
    private FeatureRecordService featureRecordService;
    @Autowired
    private FeatureOperationsService featureOperationsService;


    @GetMapping("/{type}")
    public List<Map<String, Object>> list(@PathVariable String type, Authentication authentication) {
        String featureType = validType(type);
        AuthUser user = authUser(authentication);
        requireRecordRole(user, featureType);
        return featureRecordService.list(featureType, String.valueOf(user.id()));
    }

    @PostMapping("/{type}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@PathVariable String type, Authentication authentication,
                                      @RequestBody Map<String, Object> data) {
        String featureType = validType(type);
        AuthUser user = authUser(authentication);
        requireRecordRole(user, featureType);
        return featureRecordService.create(featureType, String.valueOf(user.id()), data);
    }

    @PutMapping("/{type}/{id}")
    public Map<String, Object> update(@PathVariable String type, @PathVariable String id,
                                      Authentication authentication, @RequestBody Map<String, Object> data) {
        String featureType = validType(type);
        AuthUser user = authUser(authentication);
        requireRecordRole(user, featureType);
        return featureRecordService.update(featureType, id, String.valueOf(user.id()), data);
    }

    @DeleteMapping("/{type}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String type, @PathVariable String id, Authentication authentication) {
        String featureType = validType(type);
        AuthUser user = authUser(authentication);
        requireRecordRole(user, featureType);
        featureRecordService.delete(featureType, id, String.valueOf(user.id()));
    }

    @PostMapping("/meal-planner/recommend")
    public Map<String, Object> recommend(@RequestBody Map<String, Object> input) {
        return featureOperationsService.recommend(input);
    }

    @PostMapping("/pricing/quote")
    public Map<String, Object> quote(@RequestBody Map<String, Object> input) {
        return featureOperationsService.quote(input);
    }

    @PostMapping("/analytics/forecast")
    public Map<String, Object> forecast(@RequestBody Map<String, Object> input, Authentication authentication) {
        return featureOperationsService.forecast(input, authUser(authentication).role());
    }

    @PostMapping("/delivery/optimize")
    public Map<String, Object> optimizeDelivery(@RequestBody Map<String, Object> input,
                                               Authentication authentication) {
        return featureOperationsService.optimizeDelivery(input, authUser(authentication).role());
    }

    private AuthUser authUser(Authentication authentication) {
        return (AuthUser) authentication.getPrincipal();
    }

    private void requireRecordRole(AuthUser user, String type) {
        if (type.equals("restaurant-insights") && !Set.of("RESTAURANT_OWNER", "ADMIN").contains(user.role())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Restaurant owner or admin role required");
        }
        if (type.equals("delivery-plans") && !Set.of("DELIVERY_PARTNER", "ADMIN").contains(user.role())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Delivery partner or admin role required");
        }
    }

    private String validType(String type) {
        if (!FEATURE_TYPES.contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown feature category");
        }
        return type;
    }
}
