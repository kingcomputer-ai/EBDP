package com.ebdp.repair.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotBlank(message = "Please explain what is included in the estimate")
    private String description;

    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }

    public BigDecimal getPartsCost() { return partsCost; }
    public void setPartsCost(BigDecimal partsCost) { this.partsCost = partsCost; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
