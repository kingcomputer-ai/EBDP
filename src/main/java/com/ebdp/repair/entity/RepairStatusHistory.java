package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.RepairStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Audit trail recording every status change of a RepairRequest.
 */
@Entity
@Table(name = "repair_status_history")
public class RepairStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private RepairRequest repairRequest;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private RepairStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private RepairStatus toStatus;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "changed_by_user_id", nullable = false)
    private User changedBy;

    @Column(name = "note", length = 400)
    private String note;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    public RepairStatusHistory() {
    }

    public RepairStatusHistory(RepairRequest repairRequest, RepairStatus fromStatus, RepairStatus toStatus, User changedBy, String note) {
        this.repairRequest = repairRequest;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.note = note;
        this.changedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public RepairRequest getRepairRequest() {
        return repairRequest;
    }

    public RepairStatus getFromStatus() {
        return fromStatus;
    }

    public RepairStatus getToStatus() {
        return toStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
