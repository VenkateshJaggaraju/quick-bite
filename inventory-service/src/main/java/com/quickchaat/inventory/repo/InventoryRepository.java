package com.quickchaat.inventory.repo;

import com.quickchaat.inventory.model.InventoryItem;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long>, JpaSpecificationExecutor<InventoryItem> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select item from InventoryItem item where item.menuItemId in :ids order by item.menuItemId")
    List<InventoryItem> lockAll(Collection<Long> ids);

    @Query("select item from InventoryItem item where item.quantity - item.reserved <= item.lowStockThreshold")
    List<InventoryItem> findLowStock();
}
