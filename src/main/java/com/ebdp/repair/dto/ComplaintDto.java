package com.ebdp.repair.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Form data for submitting a complaint.
 */
public class ComplaintDto {

    private Long repairRequestId;

    @NotBlank(message = "{validation.complaint.subject}")
    private String subject;

    @NotBlank(message = "{validation.complaint.description}")
    private String description;

    public Long getRepairRequestId() { return repairRequestId; }
    public void setRepairRequestId(Long repairRequestId) { this.repairRequestId = repairRequestId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
