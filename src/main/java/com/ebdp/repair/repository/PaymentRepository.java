package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Payment;
import com.ebdp.repair.entity.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByRepairRequestIdOrderByPaidAtDesc(Long repairRequestId);
    List<Payment> findAllByOrderByPaidAtDesc();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.repairRequest.technician.id = :techId")
    BigDecimal sumEarningsByTechnicianId(@Param("techId") Long technicianId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p")
    BigDecimal sumTotalPayments();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentStatus = :status")
    BigDecimal sumPaymentsByStatus(@Param("status") PaymentStatus status);
}
