package com.ebdp.repair.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Form data for a technician submitting a cost estimate.
 */
public class CostEstimateDto {

    @NotNull(message = "Labor cost is required")
    @DecimalMin(value = "0.00", message = "Labor cost cannot be negative")
    private BigDecimal laborCost;

    @NotNull(message = "Parts cost is required")
    @DecimalMin(value = "0.00", message = "Parts cost cannot be negative")
    private BigDecimal partsCost;

    @DecimalMin(value = "0.00", message = "Travel fee cannot be negative")
    private BigDecimal travelFee = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "Other charges cannot be negative")
    private BigDecimal otherCharges = BigDecimal.ZERO;

    @Size(max = 120, message = "Estimated completion time must be 120 characters or less")
    private String estimatedCompletionTime;

    @NotBlank(message = "Please explain what is included in the estimate")
    private String description;

    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }

    public BigDecimal getPartsCost() { return partsCost; }
    public void setPartsCost(BigDecimal partsCost) { this.partsCost = partsCost; }

    public BigDecimal getTravelFee() { return travelFee; }
    public void setTravelFee(BigDecimal travelFee) { this.travelFee = travelFee; }

    public BigDecimal getOtherCharges() { return otherCharges; }
    public void setOtherCharges(BigDecimal otherCharges) { this.otherCharges = otherCharges; }

    public String getEstimatedCompletionTime() { return estimatedCompletionTime; }
    public void setEstimatedCompletionTime(String estimatedCompletionTime) { this.estimatedCompletionTime = estimatedCompletionTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
