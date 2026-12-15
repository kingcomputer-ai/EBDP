package com.ebdp.repair.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Audit log recording changes to financial settings, commissions, and revenue transactions.
 */
@Entity
@Table(name = "financial_audit_logs", indexes = {
        @Index(name = "idx_fal_created", columnList = "created_at")
})
public class FinancialAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "actor_user_id")
    private User actor;

    @Column(name = "action", nullable = false, length = 120)
    private String action;

    @Column(name = "details", nullable = false, length = 800)
    private String details;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public FinancialAuditLog() {}

    public FinancialAuditLog(User actor, String action, String details) {
        this.actor = actor;
        this.action = action;
        this.details = details;
    }

    public Long getId() { return id; }
    public User getActor() { return actor; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
