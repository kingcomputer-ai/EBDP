package com.ebdp.repair.repository;

import com.ebdp.repair.entity.RepairRequest;
import com.ebdp.repair.entity.enums.RepairStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {
    List<RepairRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<RepairRequest> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    List<RepairRequest> findByTechnicianIdAndStatusOrderByCreatedAtDesc(Long technicianId, RepairStatus status);
    List<RepairRequest> findByTechnicianIsNullAndStatusOrderByCreatedAtDesc(RepairStatus status);
    List<RepairRequest> findAllByOrderByCreatedAtDesc();
    long countByStatus(RepairStatus status);
    long countByCustomerId(Long customerId);
    long countByCustomerIdAndStatus(Long customerId, RepairStatus status);
    long countByTechnicianId(Long technicianId);
    long countByTechnicianIdAndStatus(Long technicianId, RepairStatus status);
    long countByCategoryId(Long categoryId);
    long countByCustomerIdAndStatusIn(Long customerId, List<RepairStatus> statuses);

    @Query("SELECT r.category.id, COUNT(r.id) FROM RepairRequest r GROUP BY r.category.id")
    List<Object[]> countRequestsByCategory();
}
