package com.ebdp.repository;

import com.ebdp.model.RepairReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RepairReviewRepository extends JpaRepository<RepairReview, Long> {
    Optional<RepairReview> findByRepairRequest_Id(Long repairRequestId);
    List<RepairReview> findByTechnician_IdOrderByCreatedAtDesc(Long technicianId);
    List<RepairReview> findByTechnician_IdAndApprovedTrueOrderByCreatedAtDesc(Long technicianId);
    List<RepairReview> findByApprovedFalseOrderByCreatedAtDesc();
}