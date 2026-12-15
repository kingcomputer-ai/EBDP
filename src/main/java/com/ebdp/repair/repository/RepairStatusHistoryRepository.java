package com.ebdp.repair.repository;

import com.ebdp.repair.entity.RepairStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairStatusHistoryRepository extends JpaRepository<RepairStatusHistory, Long> {
    List<RepairStatusHistory> findByRepairRequestIdOrderByChangedAtAsc(Long repairRequestId);
}
