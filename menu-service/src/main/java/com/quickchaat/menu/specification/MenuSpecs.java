package com.quickchaat.menu.specification;

import com.quickchaat.menu.model.MenuItem;
import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

public final class MenuSpecs {
    private MenuSpecs() {
    }

    public static Specification<MenuItem> search(String q, Long restaurantId, Boolean available, BigDecimal maxPrice) {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (q != null && !q.isBlank()) predicates.add(cb.like(cb.lower(root.get("name")), "%" + q.toLowerCase() + "%"));
            if (restaurantId != null) predicates.add(cb.equal(root.get("restaurantId"), restaurantId));
            if (available != null) predicates.add(cb.equal(root.get("available"), available));
            if (maxPrice != null) predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
