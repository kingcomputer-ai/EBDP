package com.ebdp.repair.repository;

import com.ebdp.repair.entity.CostEstimate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CostEstimateRepository extends JpaRepository<CostEstimate, Long> {
    List<CostEstimate> findByRepairRequestIdOrderBySentAtDesc(Long repairRequestId);
    Optional<CostEstimate> findTopByRepairRequestIdOrderBySentAtDesc(Long repairRequestId);
}
