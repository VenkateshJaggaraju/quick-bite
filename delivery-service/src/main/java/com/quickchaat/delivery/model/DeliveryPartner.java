package com.quickchaat.delivery.model;

import jakarta.persistence.*;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "delivery_partners")
@Getter
@Setter
@NoArgsConstructor
public class DeliveryPartner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;
    private String name;
    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;
    private String phone;
    private boolean available;
    private Double latitude;
    private Double longitude;
    @Column(name = "location_updated_at")
    private Instant locationUpdatedAt;
}
