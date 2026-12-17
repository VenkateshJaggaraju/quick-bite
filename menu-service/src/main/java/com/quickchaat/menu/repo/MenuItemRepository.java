package com.quickchaat.menu.repo;

import com.quickchaat.menu.model.MenuItem;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long>, JpaSpecificationExecutor<MenuItem> {
    @EntityGraph(attributePaths = "category")
    List<MenuItem> findByRestaurantIdOrderByIdAsc(Long restaurantId);
    List<MenuItem> findByRestaurantIdAndIdIn(Long restaurantId, Collection<Long> ids);
}
