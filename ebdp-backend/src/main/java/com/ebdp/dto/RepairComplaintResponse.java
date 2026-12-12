package com.ebdp.dto;

import com.ebdp.model.*;
import java.time.LocalDateTime;

public record RepairComplaintResponse(Long id, Long repairRequestId, String requestTitle,
        String description, ComplaintStatus status, String adminNote, LocalDateTime createdAt,
        String customerUsername) {
    public static RepairComplaintResponse from(RepairComplaint c) {
        return new RepairComplaintResponse(c.getId(), c.getRepairRequest().getId(),
                c.getRepairRequest().getTitle(), c.getDescription(), c.getStatus(),
                c.getAdminNote(), c.getCreatedAt(), c.getCustomer().getUsername());
    }
}