package com.quickchaat.featureservice.service.impl;

import com.quickchaat.featureservice.service.FeatureOperationsService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class FeatureOperationsServiceImpl implements FeatureOperationsService {
    private static final Set<String> RESTAURANT_ROLES = Set.of("RESTAURANT_OWNER", "ADMIN");
    private static final Set<String> DELIVERY_ROLES = Set.of("DELIVERY_PARTNER", "ADMIN");

    @Override
    public Map<String, Object> recommend(Map<String, Object> input) {
        double budget = number(input.get("budget"), 500);
        String mood = String.valueOf(input.getOrDefault("mood", "balanced"));
        String diet = String.valueOf(input.getOrDefault("diet", "any"));
        String[][] options = {
                {"Veg bowl", "balanced", "vegetarian", "230"},
                {"Paneer wrap", "comfort", "vegetarian", "260"},
                {"Grilled chicken rice", "protein", "non-vegetarian", "340"},
                {"Lentil thali", "balanced", "vegan", "190"},
                {"Tofu stir-fry", "light", "vegan", "250"},
                {"Egg protein box", "protein", "non-vegetarian", "280"}
        };
        List<Map<String, Object>> picks = new ArrayList<>();
        for (String[] option : options) {
            double price = Double.parseDouble(option[3]);
            boolean matchesDiet = diet.equals("any") || diet.equals(option[2])
                    || diet.equals("vegetarian") && option[2].equals("vegan");
            boolean matchesMood = mood.equals("balanced") || mood.equals(option[1]);
            if (price <= budget && matchesDiet && matchesMood) {
                picks.add(Map.of("dish", option[0], "estimatedPrice", price, "diet", option[2],
                        "reason", "Matches your budget and preference"));
            }
        }
        if (picks.isEmpty()) {
            picks.add(Map.of("dish", "Budget-friendly seasonal meal", "estimatedPrice", Math.max(100, budget * .6),
                    "diet", diet, "reason", "Fallback recommendation based on budget"));
        }
        return Map.of("recommendations", picks,
                "disclaimer", "Rule-based MVP recommendations; connect a nutrition/AI provider for personalized dietary advice.");
    }

    @Override
    public Map<String, Object> quote(Map<String, Object> input) {
        double subtotal = number(input.get("subtotal"), 0);
        double delivery = number(input.get("deliveryFee"), 35);
        double platform = number(input.get("platformFee"), 5);
        double tax = number(input.get("tax"), subtotal * .05);
        double discount = number(input.get("discount"), 0);
        double total = Math.max(0, subtotal + delivery + platform + tax - discount);
        return Map.of("subtotal", subtotal, "deliveryFee", delivery, "platformFee", platform, "tax", tax,
                "discount", discount, "total", total,
                "restaurantNetBeforeRestaurantTaxes", Math.max(0, subtotal - discount), "currency", "INR");
    }

    @Override
    public Map<String, Object> forecast(Map<String, Object> input, String role) {
        requireRole(RESTAURANT_ROLES, role, "Restaurant owner or admin role required");
        Object rawSales = input.getOrDefault("dailySales", List.of());
        if (!(rawSales instanceof List<?> sales)) {
            throw new IllegalArgumentException("dailySales must be a list");
        }
        double average = sales.stream().mapToDouble(value -> number(value, 0)).average()
                .orElse(number(input.get("averageDailyOrders"), 20));
        double trend = number(input.get("trendPercent"), 0);
        double forecast = Math.max(0, Math.round(average * (1 + trend / 100) * 1.15));
        return Map.of("baselineDailyOrders", average, "trendPercent", trend, "forecastTomorrow", forecast,
                "suggestedPrepBuffer", Math.ceil(forecast * .12),
                "model", "moving-average + user trend heuristic",
                "disclaimer", "Forecast is a planning estimate, not a trained ML prediction.");
    }

    @Override
    public Map<String, Object> optimizeDelivery(Map<String, Object> input, String role) {
        requireRole(DELIVERY_ROLES, role, "Delivery partner or admin role required");
        Object rawOrders = input.getOrDefault("orders", List.of());
        if (!(rawOrders instanceof List<?> orders)) {
            throw new IllegalArgumentException("orders must be a list");
        }
        List<Map<String, Object>> ranked = new ArrayList<>();
        for (Object order : orders) {
            if (!(order instanceof Map<?, ?> orderMap)) {
                throw new IllegalArgumentException("Each order must be an object");
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> typedOrder = (Map<String, Object>) orderMap;
            ranked.add(typedOrder);
        }
        ranked.sort(Comparator.comparingDouble(order -> number(order.get("distanceKm"), 999)));
        return Map.of("suggestedOrder", ranked,
                "strategy", "nearest-first; extend with live traffic, partner capacity and geospatial routing",
                "estimatedBatchSize", ranked.size());
    }

    private void requireRole(Set<String> allowed, String role, String message) {
        if (!allowed.contains(role)) {
            throw new AccessDeniedException(message);
        }
    }

    private double number(Object value, double fallback) {
        try {
            return value == null ? fallback : Double.parseDouble(value.toString());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
