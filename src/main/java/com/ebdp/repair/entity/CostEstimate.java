package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.EstimateDecision;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cost estimate prepared by an assigned technician for a repair request.
 * Uses BigDecimal for exact currency calculations.
 */
@Entity
@Table(name = "cost_estimates")
public class CostEstimate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "estimate_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "request_id", nullable = false)
    private RepairRequest repairRequest;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private Technician technician;

    @Column(name = "labor_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal laborCost;

    @Column(name = "parts_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal partsCost;

    @Column(name = "travel_fee", nullable = false, precision = 12, scale = 2)
    private BigDecimal travelFee = BigDecimal.ZERO;

    @Column(name = "other_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal otherCharges = BigDecimal.ZERO;

    @Column(name = "total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "estimated_completion_time", length = 120)
    private String estimatedCompletionTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_decision", nullable = false, length = 20)
    private EstimateDecision customerDecision = EstimateDecision.PENDING;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    @Column(name = "decided_at")
    private LocalDateTime decidedAt;

    public CostEstimate() {
    }

    /**
     * Computes totalCost = laborCost + partsCost + travelFee + otherCharges safely.
     */
    public void calculateTotal() {
        BigDecimal labor = laborCost != null ? laborCost : BigDecimal.ZERO;
        BigDecimal parts = partsCost != null ? partsCost : BigDecimal.ZERO;
        BigDecimal travel = travelFee != null ? travelFee : BigDecimal.ZERO;
        BigDecimal other = otherCharges != null ? otherCharges : BigDecimal.ZERO;
        this.totalCost = labor.add(parts).add(travel).add(other);
    }

    /**
     * Returns the repair-only subtotal (labor + parts), excluding travel/other charges.
     */
    public BigDecimal getEligibleRepairAmount() {
        BigDecimal labor = laborCost != null ? laborCost : BigDecimal.ZERO;
        BigDecimal parts = partsCost != null ? partsCost : BigDecimal.ZERO;
        return labor.add(parts);
    }

    public Long getId() {
        return id;
    }

    public RepairRequest getRepairRequest() {
        return repairRequest;
    }

    public void setRepairRequest(RepairRequest repairRequest) {
        this.repairRequest = repairRequest;
    }

    public Technician getTechnician() {
        return technician;
    }

    public void setTechnician(Technician technician) {
        this.technician = technician;
    }

    public BigDecimal getLaborCost() {
        return laborCost;
    }

    public void setLaborCost(BigDecimal laborCost) {
        this.laborCost = laborCost;
    }

    public BigDecimal getPartsCost() {
        return partsCost;
    }

    public void setPartsCost(BigDecimal partsCost) {
        this.partsCost = partsCost;
    }

    public BigDecimal getTravelFee() {
        return travelFee;
    }

    public void setTravelFee(BigDecimal travelFee) {
        this.travelFee = travelFee != null ? travelFee : BigDecimal.ZERO;
    }

    public BigDecimal getOtherCharges() {
        return otherCharges;
    }

    public void setOtherCharges(BigDecimal otherCharges) {
        this.otherCharges = otherCharges != null ? otherCharges : BigDecimal.ZERO;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEstimatedCompletionTime() {
        return estimatedCompletionTime;
    }

    public void setEstimatedCompletionTime(String estimatedCompletionTime) {
        this.estimatedCompletionTime = estimatedCompletionTime;
    }

    public EstimateDecision getCustomerDecision() {
        return customerDecision;
    }

    public void setCustomerDecision(EstimateDecision customerDecision) {
        this.customerDecision = customerDecision;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    public void setDecidedAt(LocalDateTime decidedAt) {
        this.decidedAt = decidedAt;
    }
}
