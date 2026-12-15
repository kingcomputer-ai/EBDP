package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.PaymentStatus;
import com.ebdp.repair.entity.enums.SubscriptionStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Tracks a technician's subscription lifecycle, payment verification, and renewal consent.
 */
@Entity
@Table(name = "technician_subscriptions", indexes = {
        @Index(name = "idx_sub_tech_status", columnList = "technician_id, status"),
        @Index(name = "idx_sub_expiry", columnList = "expiry_date")
})
public class TechnicianSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private Technician technician;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private SubscriptionPlan plan;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private SubscriptionStatus status = SubscriptionStatus.PENDING_PAYMENT;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "auto_renew_consent", nullable = false)
    private boolean autoRenewConsent = false;

    @Column(name = "payment_transaction_ref", length = 120)
    private String paymentTransactionRef;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }

    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }

    public SubscriptionPlan getPlan() { return plan; }
    public void setPlan(SubscriptionPlan plan) { this.plan = plan; }

    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }

    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }

    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public boolean isAutoRenewConsent() { return autoRenewConsent; }
    public void setAutoRenewConsent(boolean autoRenewConsent) { this.autoRenewConsent = autoRenewConsent; }

    public String getPaymentTransactionRef() { return paymentTransactionRef; }
    public void setPaymentTransactionRef(String paymentTransactionRef) { this.paymentTransactionRef = paymentTransactionRef; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
