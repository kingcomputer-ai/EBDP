package com.ebdp.repository;

import com.ebdp.model.RepairRequest;
import com.ebdp.model.RepairRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {
    List<RepairRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    Optional<RepairRequest> findByIdAndCustomer_Id(Long id, Long customerId);
    Optional<RepairRequest> findByIdAndTechnician_Id(Long id, Long technicianId);
    List<RepairRequest> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    List<RepairRequest> findByStatusOrderByCreatedAtDesc(RepairRequestStatus status);
    long countByStatus(RepairRequestStatus status);
}
