package com.ebdp.repair.repository;

import com.ebdp.repair.entity.FinancialAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FinancialAuditLogRepository extends JpaRepository<FinancialAuditLog, Long> {
    List<FinancialAuditLog> findAllByOrderByCreatedAtDesc();
}
