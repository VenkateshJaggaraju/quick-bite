package com.quickchaat.delivery.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
@NoArgsConstructor
public class Delivery {
    public enum Status {
        UNASSIGNED, ASSIGNED, ACCEPTED, PICKED_UP, DELIVERED, CANCELLED;

        public boolean active() {
            return this == ASSIGNED || this == ACCEPTED || this == PICKED_UP;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;
    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;
    @Column(name = "customer_id", nullable = false)
    private Long customerId;
    @Column(name = "partner_id")
    private Long partnerId;
    @Column(name = "declined_partner_id")
    private Long declinedPartnerId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.UNASSIGNED;
    @Column(name = "pickup_address")
    private String pickupAddress;
    @Column(name = "drop_address")
    private String dropAddress;
    @Column(name = "pickup_lat")
    private Double pickupLat;
    @Column(name = "pickup_lng")
    private Double pickupLng;
    @Column(name = "created_at")
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();
}
