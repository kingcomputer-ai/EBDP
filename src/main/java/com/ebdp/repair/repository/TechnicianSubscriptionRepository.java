package com.ebdp.repair.repository;

import com.ebdp.repair.entity.TechnicianSubscription;
import com.ebdp.repair.entity.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TechnicianSubscriptionRepository extends JpaRepository<TechnicianSubscription, Long> {
    List<TechnicianSubscription> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    Optional<TechnicianSubscription> findTopByTechnicianIdAndStatusOrderByExpiryDateDesc(Long technicianId, SubscriptionStatus status);
    List<TechnicianSubscription> findByStatusAndExpiryDateBefore(SubscriptionStatus status, LocalDateTime now);
    long countByStatus(SubscriptionStatus status);
    List<TechnicianSubscription> findAllByOrderByCreatedAtDesc();
}
