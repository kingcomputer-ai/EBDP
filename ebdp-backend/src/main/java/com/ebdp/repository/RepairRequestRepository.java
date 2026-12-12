package com.ebdp.repository;

import com.ebdp.model.RepairRequest;
import com.ebdp.model.RepairRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {
    List<RepairRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<RepairRequest> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    List<RepairRequest> findByStatusOrderByCreatedAtDesc(RepairRequestStatus status);
}
