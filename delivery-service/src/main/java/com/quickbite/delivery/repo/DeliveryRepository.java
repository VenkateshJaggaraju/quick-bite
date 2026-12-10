package com.quickbite.delivery.repo;

import com.quickbite.delivery.model.Delivery;
import com.quickbite.delivery.model.Delivery.Status;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderId(UUID orderId);
    List<Delivery> findByPartnerIdOrderByIdDesc(Long partnerId);
    List<Delivery> findByStatusOrderByIdAsc(Status status);
}
