package com.ebdp.repair.repository;

import com.ebdp.repair.entity.SubscriptionPlan;
import com.ebdp.repair.entity.enums.SubscriptionTier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, Long> {
    Optional<SubscriptionPlan> findByTier(SubscriptionTier tier);
    List<SubscriptionPlan> findByActiveTrueOrderByPriceAsc();
    List<SubscriptionPlan> findAllByOrderByPriceAsc();
}
