package com.ebdp.repair.repository;

import com.ebdp.repair.entity.PaymentTransaction;
import com.ebdp.repair.entity.enums.PaymentPurpose;
import com.ebdp.repair.entity.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    Optional<PaymentTransaction> findByTransactionReference(String transactionReference);
    boolean existsByTransactionReference(String transactionReference);
    List<PaymentTransaction> findAllByOrderByCreatedAtDesc();
    List<PaymentTransaction> findByStatusOrderByCreatedAtDesc(PaymentStatus status);
    List<PaymentTransaction> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentTransaction p WHERE p.purpose = :purpose AND p.status = 'CONFIRMED'")
    BigDecimal sumConfirmedRevenueByPurpose(@Param("purpose") PaymentPurpose purpose);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentTransaction p WHERE p.purpose = :purpose AND p.status = 'CONFIRMED' AND p.createdAt BETWEEN :start AND :end")
    BigDecimal sumConfirmedRevenueByPurposeBetween(@Param("purpose") PaymentPurpose purpose,
                                                   @Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);
}
