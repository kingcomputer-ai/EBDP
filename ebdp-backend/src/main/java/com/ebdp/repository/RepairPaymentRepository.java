package com.ebdp.repository;

import com.ebdp.model.RepairPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairPaymentRepository extends JpaRepository<RepairPayment,Long> {
    List<RepairPayment> findByCustomer_IdOrderBySubmittedAtDesc(Long customerId);
    List<RepairPayment> findAllByOrderBySubmittedAtDesc();
    List<RepairPayment> findByRepairRequest_Id(Long repairRequestId);
    long countByStatus(com.ebdp.model.PaymentRecordStatus status);
}