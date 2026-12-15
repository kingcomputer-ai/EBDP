package com.ebdp.repair.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable commission record generated once per COMPLETED repair request.
 * Unique constraint on repair_request_id guarantees no duplicate commission charges.
 */
@Entity
@Table(name = "commission_transactions", indexes = {
        @Index(name = "idx_comm_tech", columnList = "technician_id"),
        @Index(name = "idx_comm_created", columnList = "created_at")
})
public class CommissionTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "commission_id")
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "request_id", nullable = false, unique = true)
    private RepairRequest repairRequest;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private Technician technician;

    @Column(name = "repair_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal repairAmount;

    @Column(name = "travel_fee_excluded", nullable = false, precision = 12, scale = 2)
    private BigDecimal travelFeeExcluded = BigDecimal.ZERO;

    @Column(name = "commission_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionRate;

    @Column(name = "commission_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal commissionAmount;

    @Column(name = "technician_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal technicianAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }

    public RepairRequest getRepairRequest() { return repairRequest; }
    public void setRepairRequest(RepairRequest repairRequest) { this.repairRequest = repairRequest; }

    public Technician getTechnician() { return technician; }
    public void setTechnician(Technician technician) { this.technician = technician; }

    public BigDecimal getRepairAmount() { return repairAmount; }
    public void setRepairAmount(BigDecimal repairAmount) { this.repairAmount = repairAmount; }

    public BigDecimal getTravelFeeExcluded() { return travelFeeExcluded; }
    public void setTravelFeeExcluded(BigDecimal travelFeeExcluded) { this.travelFeeExcluded = travelFeeExcluded; }

    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }

    public BigDecimal getCommissionAmount() { return commissionAmount; }
    public void setCommissionAmount(BigDecimal commissionAmount) { this.commissionAmount = commissionAmount; }

    public BigDecimal getTechnicianAmount() { return technicianAmount; }
    public void setTechnicianAmount(BigDecimal technicianAmount) { this.technicianAmount = technicianAmount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
