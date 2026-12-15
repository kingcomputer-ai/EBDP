package com.ebdp.repair.service;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.EstimateDecision;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Manages platform commission settings, per-completed-repair commission calculation,
 * duplicate prevention, and financial audit logging.
 */
@Service
public class CommissionService {

    private final CommissionSettingsRepository settingsRepository;
    private final CommissionTransactionRepository transactionRepository;
    private final CostEstimateRepository estimateRepository;
    private final FinancialAuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public CommissionService(CommissionSettingsRepository settingsRepository,
                             CommissionTransactionRepository transactionRepository,
                             CostEstimateRepository estimateRepository,
                             FinancialAuditLogRepository auditLogRepository,
                             UserRepository userRepository,
                             NotificationService notificationService) {
        this.settingsRepository = settingsRepository;
        this.transactionRepository = transactionRepository;
        this.estimateRepository = estimateRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public CommissionSettings getCurrentSettings() {
        return settingsRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> {
                    CommissionSettings defaults = new CommissionSettings();
                    defaults.setCommissionPercent(new BigDecimal("10.00"));
                    defaults.setIncludeTravelFee(false);
                    return settingsRepository.save(defaults);
                });
    }

    @Transactional
    public CommissionSettings updateSettings(Long actorUserId, BigDecimal commissionPercent, boolean includeTravelFee) {
        if (commissionPercent == null
                || commissionPercent.compareTo(BigDecimal.ZERO) < 0
                || commissionPercent.compareTo(new BigDecimal("50.00")) > 0) {
            throw new BusinessRuleException("Commission percentage must be between 0.00% and 50.00%.");
        }
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CommissionSettings settings = getCurrentSettings();
        BigDecimal oldRate = settings.getCommissionPercent();
        settings.setCommissionPercent(commissionPercent.setScale(2, RoundingMode.HALF_UP));
        settings.setIncludeTravelFee(includeTravelFee);
        settings.setUpdatedBy(actor);
        settings.setUpdatedAt(LocalDateTime.now());
        CommissionSettings saved = settingsRepository.save(settings);

        auditLogRepository.save(new FinancialAuditLog(
                actor,
                "UPDATE_COMMISSION_SETTINGS",
                "Changed commission rate from " + oldRate + "% to " + saved.getCommissionPercent()
                        + "% (includeTravelFee=" + includeTravelFee + ")"));

        return saved;
    }

    /**
     * Records a commission transaction for a COMPLETED repair request.
     * Prevents duplicate charging for the same repair request.
     */
    @Transactional
    public Optional<CommissionTransaction> recordCommissionForCompletedRepair(RepairRequest request) {
        if (request == null || request.getStatus() != RepairStatus.COMPLETED || request.getTechnician() == null) {
            return Optional.empty();
        }
        if (transactionRepository.existsByRepairRequestId(request.getId())) {
            return transactionRepository.findByRepairRequestId(request.getId());
        }

        Optional<CostEstimate> estimateOpt = estimateRepository.findTopByRepairRequestIdOrderBySentAtDesc(request.getId());
        if (estimateOpt.isEmpty()) {
            return Optional.empty();
        }
        CostEstimate estimate = estimateOpt.get();
        if (estimate.getCustomerDecision() != EstimateDecision.ACCEPTED) {
            return Optional.empty();
        }

        CommissionSettings settings = getCurrentSettings();
        BigDecimal repairSubtotal = estimate.getEligibleRepairAmount();
        BigDecimal extraFees = estimate.getTravelFee().add(estimate.getOtherCharges());
        BigDecimal basis = settings.isIncludeTravelFee() ? repairSubtotal.add(extraFees) : repairSubtotal;
        BigDecimal excluded = settings.isIncludeTravelFee() ? BigDecimal.ZERO : extraFees;

        BigDecimal rate = settings.getCommissionPercent();
        BigDecimal commissionAmount = basis.multiply(rate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal technicianAmount = basis.subtract(commissionAmount);

        CommissionTransaction tx = new CommissionTransaction();
        tx.setRepairRequest(request);
        tx.setTechnician(request.getTechnician());
        tx.setRepairAmount(basis);
        tx.setTravelFeeExcluded(excluded);
        tx.setCommissionRate(rate);
        tx.setCommissionAmount(commissionAmount);
        tx.setTechnicianAmount(technicianAmount);
        CommissionTransaction saved = transactionRepository.save(tx);

        auditLogRepository.save(new FinancialAuditLog(
                request.getTechnician().getUser(),
                "COMMISSION_RECORDED",
                "Request #" + request.getId() + " completed. Basis ETB " + basis
                        + ", Rate " + rate + "%, Platform Commission ETB " + commissionAmount
                        + ", Technician Net ETB " + technicianAmount));

        notificationService.notifyUser(request.getTechnician().getUser(),
                "Commission & Earnings Recorded (#" + request.getId() + ")",
                "Net repair earnings: ETB " + technicianAmount + " (Platform commission: ETB " + commissionAmount + ").");

        return Optional.of(saved);
    }

    public List<CommissionTransaction> getTechnicianTransactions(Long technicianId) {
        return transactionRepository.findByTechnicianIdOrderByCreatedAtDesc(technicianId);
    }

    public BigDecimal getTechnicianNetEarnings(Long technicianId) {
        return transactionRepository.sumTechnicianNetEarnings(technicianId);
    }

    public List<CommissionTransaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc();
    }

    public BigDecimal getTotalCommissionRevenue() {
        return transactionRepository.sumTotalCommissions();
    }

    public List<FinancialAuditLog> getAuditLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
