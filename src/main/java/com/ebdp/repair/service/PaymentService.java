package com.ebdp.repair.service;

import com.ebdp.repair.entity.FinancialAuditLog;
import com.ebdp.repair.entity.PaymentTransaction;
import com.ebdp.repair.entity.User;
import com.ebdp.repair.entity.enums.PaymentGatewayType;
import com.ebdp.repair.entity.enums.PaymentPurpose;
import com.ebdp.repair.entity.enums.PaymentStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.FinancialAuditLogRepository;
import com.ebdp.repair.repository.PaymentTransactionRepository;
import com.ebdp.repair.service.payment.PaymentGateway;
import com.ebdp.repair.service.payment.PaymentVerificationResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Coordinates payment creation, server-side gateway verification, duplicate prevention,
 * and revenue reporting across all platform payment purposes.
 */
@Service
public class PaymentService {

    private final PaymentTransactionRepository transactionRepository;
    private final FinancialAuditLogRepository auditLogRepository;
    private final Map<PaymentGatewayType, PaymentGateway> gateways;

    public PaymentService(PaymentTransactionRepository transactionRepository,
                          FinancialAuditLogRepository auditLogRepository,
                          List<PaymentGateway> gatewayList) {
        this.transactionRepository = transactionRepository;
        this.auditLogRepository = auditLogRepository;
        this.gateways = gatewayList.stream()
                .collect(Collectors.toMap(PaymentGateway::getType, Function.identity()));
    }

    @Transactional
    public PaymentTransaction createPendingTransaction(User user,
                                                       PaymentPurpose purpose,
                                                       Long referenceEntityId,
                                                       BigDecimal amount,
                                                       PaymentGatewayType gatewayType) {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionReference("EBDP-" + purpose.name().substring(0, 3) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        tx.setUser(user);
        tx.setPurpose(purpose);
        tx.setReferenceEntityId(referenceEntityId);
        tx.setAmount(amount);
        tx.setGatewayType(gatewayType);
        tx.setStatus(PaymentStatus.PENDING);
        tx.setStatusMessage("Awaiting server-side payment verification.");
        return transactionRepository.save(tx);
    }

    @Transactional
    public PaymentTransaction verifyAndConfirm(String transactionReference, String providerReference) {
        PaymentTransaction tx = transactionRepository.findByTransactionReference(transactionReference)
                .orElseThrow(() -> new ResourceNotFoundException("Payment transaction not found."));

        if (tx.getStatus() == PaymentStatus.CONFIRMED) {
            throw new BusinessRuleException("This payment transaction has already been confirmed.");
        }

        PaymentGateway gateway = gateways.get(tx.getGatewayType());
        if (gateway == null) {
            throw new BusinessRuleException("Unsupported payment gateway: " + tx.getGatewayType());
        }

        PaymentVerificationResult result = gateway.verifyTransaction(tx, providerReference);
        if (!result.verified()) {
            tx.setStatusMessage(result.message());
            transactionRepository.save(tx);
            auditLogRepository.save(new FinancialAuditLog(
                    tx.getUser(), "PAYMENT_VERIFICATION_FAILED",
                    "Ref " + tx.getTransactionReference() + ": " + result.message()));
            throw new BusinessRuleException(result.message());
        }

        tx.setStatus(PaymentStatus.CONFIRMED);
        tx.setGatewayTransactionId(result.gatewayTransactionId());
        tx.setStatusMessage(result.message());
        tx.setVerifiedAt(LocalDateTime.now());
        PaymentTransaction saved = transactionRepository.save(tx);

        auditLogRepository.save(new FinancialAuditLog(
                tx.getUser(), "PAYMENT_CONFIRMED",
                "Ref " + saved.getTransactionReference() + " (" + saved.getPurpose()
                        + ") ETB " + saved.getAmount() + " via " + saved.getGatewayType()));
        return saved;
    }

    public BigDecimal getConfirmedRevenue(PaymentPurpose purpose) {
        return transactionRepository.sumConfirmedRevenueByPurpose(purpose);
    }

    public BigDecimal getConfirmedRevenueBetween(PaymentPurpose purpose, LocalDateTime start, LocalDateTime end) {
        return transactionRepository.sumConfirmedRevenueByPurposeBetween(purpose, start, end);
    }

    public List<PaymentTransaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<PaymentTransaction> getPendingTransactions() {
        return transactionRepository.findByStatusOrderByCreatedAtDesc(PaymentStatus.PENDING);
    }
}
