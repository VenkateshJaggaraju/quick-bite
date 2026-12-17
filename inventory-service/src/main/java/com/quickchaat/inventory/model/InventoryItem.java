package com.quickchaat.inventory.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
public class InventoryItem {
    @Id
    @Column(name = "menu_item_id")
    private Long menuItemId;
    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;
    private int quantity;
    private int reserved;
    @Column(name = "low_stock_threshold")
    private int lowStockThreshold = 5;
    @Version
    private long version;

    public int available() {
        return quantity - reserved;
    }
}
