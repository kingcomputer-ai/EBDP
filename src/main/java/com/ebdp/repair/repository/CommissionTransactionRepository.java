package com.ebdp.repair.repository;

import com.ebdp.repair.entity.CommissionTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CommissionTransactionRepository extends JpaRepository<CommissionTransaction, Long> {
    boolean existsByRepairRequestId(Long repairRequestId);
    Optional<CommissionTransaction> findByRepairRequestId(Long repairRequestId);
    List<CommissionTransaction> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    List<CommissionTransaction> findAllByOrderByCreatedAtDesc();
    List<CommissionTransaction> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COALESCE(SUM(c.commissionAmount), 0) FROM CommissionTransaction c")
    BigDecimal sumTotalCommissions();

    @Query("SELECT COALESCE(SUM(c.commissionAmount), 0) FROM CommissionTransaction c WHERE c.createdAt BETWEEN :start AND :end")
    BigDecimal sumCommissionsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COALESCE(SUM(c.technicianAmount), 0) FROM CommissionTransaction c WHERE c.technician.id = :techId")
    BigDecimal sumTechnicianNetEarnings(@Param("techId") Long technicianId);
}
