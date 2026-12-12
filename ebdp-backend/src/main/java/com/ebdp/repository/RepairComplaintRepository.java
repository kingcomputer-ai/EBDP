package com.ebdp.repository;

import com.ebdp.model.RepairComplaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairComplaintRepository extends JpaRepository<RepairComplaint, Long> {
    List<RepairComplaint> findByCustomer_IdOrderByCreatedAtDesc(Long customerId);
    List<RepairComplaint> findAllByOrderByCreatedAtDesc();
    long countByStatus(com.ebdp.model.ComplaintStatus status);
}