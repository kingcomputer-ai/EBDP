package com.ebdp.repair.service;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Manages technician subscription plans (FREE, BASIC, PREMIUM),
 * payment-gated activation, and expiration handling.
 */
@Service
public class SubscriptionService {

    private final SubscriptionPlanRepository planRepository;
    private final TechnicianSubscriptionRepository subscriptionRepository;
    private final TechnicianRepository technicianRepository;
    private final UserRepository userRepository;
    private final PaymentService paymentService;
    private final FinancialAuditLogRepository auditLogRepository;
    private final NotificationService notificationService;

    public SubscriptionService(SubscriptionPlanRepository planRepository,
                               TechnicianSubscriptionRepository subscriptionRepository,
                               TechnicianRepository technicianRepository,
                               UserRepository userRepository,
                               PaymentService paymentService,
                               FinancialAuditLogRepository auditLogRepository,
                               NotificationService notificationService) {
        this.planRepository = planRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.technicianRepository = technicianRepository;
        this.userRepository = userRepository;
        this.paymentService = paymentService;
        this.auditLogRepository = auditLogRepository;
        this.notificationService = notificationService;
    }

    public List<SubscriptionPlan> getActivePlans() {
        return planRepository.findByActiveTrueOrderByPriceAsc();
    }

    public List<SubscriptionPlan> getAllPlans() {
        return planRepository.findAllByOrderByPriceAsc();
    }

    @Transactional
    public SubscriptionPlan updatePlan(Long actorUserId, Long planId, BigDecimal price, int durationDays, String benefits) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0 || durationDays < 1) {
            throw new BusinessRuleException("Plan price must be >= 0 and duration must be at least 1 day.");
        }
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found"));

        plan.setPrice(price);
        plan.setDurationDays(durationDays);
        plan.setBenefits(benefits.trim());
        SubscriptionPlan saved = planRepository.save(plan);

        auditLogRepository.save(new FinancialAuditLog(actor, "UPDATE_SUBSCRIPTION_PLAN",
                "Updated " + saved.getTier() + " plan: ETB " + saved.getPrice() + " / " + saved.getDurationDays() + " days"));
        return saved;
    }

    @Transactional
    public TechnicianSubscription initiateSubscription(Long technicianUserId,
                                                       Long planId,
                                                       boolean autoRenewConsent,
                                                       PaymentGatewayType gatewayType) {
        Technician tech = technicianRepository.findByUserId(technicianUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician profile not found"));
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found"));

        LocalDateTime now = LocalDateTime.now();
        TechnicianSubscription sub = new TechnicianSubscription();
        sub.setTechnician(tech);
        sub.setPlan(plan);
        sub.setStartDate(now);
        sub.setExpiryDate(now.plusDays(plan.getDurationDays()));
        sub.setAutoRenewConsent(autoRenewConsent);

        if (plan.getTier() == SubscriptionTier.FREE || plan.getPrice().compareTo(BigDecimal.ZERO) == 0) {
            deactivateCurrentActive(tech.getId());
            sub.setStatus(SubscriptionStatus.ACTIVE);
            sub.setPaymentStatus(PaymentStatus.CONFIRMED);
            TechnicianSubscription saved = subscriptionRepository.save(sub);
            notificationService.notifyUser(tech.getUser(), "FREE Plan Activated",
                    "Your FREE technician subscription is active.");
            return saved;
        }

        // Paid plan: remains PENDING_PAYMENT until verified
        sub.setStatus(SubscriptionStatus.PENDING_PAYMENT);
        sub.setPaymentStatus(PaymentStatus.PENDING);
        TechnicianSubscription savedSub = subscriptionRepository.save(sub);

        PaymentTransaction tx = paymentService.createPendingTransaction(
                tech.getUser(), PaymentPurpose.SUBSCRIPTION, savedSub.getId(), plan.getPrice(), gatewayType);
        savedSub.setPaymentTransactionRef(tx.getTransactionReference());
        return subscriptionRepository.save(savedSub);
    }

    @Transactional
    public TechnicianSubscription confirmSubscriptionPayment(Long subscriptionId,
                                                             Long technicianUserId,
                                                             String providerReference) {
        TechnicianSubscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        if (!sub.getTechnician().getUser().getId().equals(technicianUserId)) {
            throw new BusinessRuleException("You can only confirm your own subscription payment.");
        }
        paymentService.verifyAndConfirm(sub.getPaymentTransactionRef(), providerReference);

        deactivateCurrentActive(sub.getTechnician().getId());
        LocalDateTime now = LocalDateTime.now();
        sub.setStartDate(now);
        sub.setExpiryDate(now.plusDays(sub.getPlan().getDurationDays()));
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setPaymentStatus(PaymentStatus.CONFIRMED);
        TechnicianSubscription saved = subscriptionRepository.save(sub);

        notificationService.notifyUser(sub.getTechnician().getUser(),
                "Subscription Activated: " + sub.getPlan().getName(),
                "Your subscription is active until " + saved.getExpiryDate().toLocalDate() + ".");
        return saved;
    }

    @Transactional
    public int expireOverdueSubscriptions() {
        List<TechnicianSubscription> overdue = subscriptionRepository
                .findByStatusAndExpiryDateBefore(SubscriptionStatus.ACTIVE, LocalDateTime.now());
        for (TechnicianSubscription sub : overdue) {
            sub.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(sub);
            notificationService.notifyUser(sub.getTechnician().getUser(),
                    "Subscription Expired",
                    "Your " + sub.getPlan().getName() + " subscription has expired. Essential FREE repair access remains available.");
        }
        return overdue.size();
    }

    private void deactivateCurrentActive(Long technicianId) {
        subscriptionRepository.findTopByTechnicianIdAndStatusOrderByExpiryDateDesc(technicianId, SubscriptionStatus.ACTIVE)
                .ifPresent(existing -> {
                    existing.setStatus(SubscriptionStatus.CANCELLED);
                    subscriptionRepository.save(existing);
                });
    }

    public Optional<TechnicianSubscription> getActiveSubscription(Long technicianId) {
        expireOverdueSubscriptions();
        return subscriptionRepository.findTopByTechnicianIdAndStatusOrderByExpiryDateDesc(
                technicianId, SubscriptionStatus.ACTIVE);
    }

    public List<TechnicianSubscription> getTechnicianHistory(Long technicianId) {
        return subscriptionRepository.findByTechnicianIdOrderByCreatedAtDesc(technicianId);
    }

    public long countActiveSubscriptions() {
        expireOverdueSubscriptions();
        return subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE);
    }
}
