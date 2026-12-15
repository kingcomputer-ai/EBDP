package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Complaint;
import com.ebdp.repair.entity.enums.ComplaintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Complaint> findAllByOrderByCreatedAtDesc();
    long countByComplaintStatus(ComplaintStatus status);
}
