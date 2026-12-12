package com.ebdp.dto;

import com.ebdp.model.RepairReview;
import java.time.LocalDateTime;

public record RepairReviewResponse(Long id, Long repairRequestId, Long technicianId,
        String technicianName, int rating, String comment, boolean approved, LocalDateTime createdAt) {
    public static RepairReviewResponse from(RepairReview review) {
        return new RepairReviewResponse(review.getId(), review.getRepairRequest().getId(),
                review.getTechnician().getId(), review.getTechnician().getUsername(),
                review.getRating(), review.getComment(), review.isApproved(), review.getCreatedAt());
    }
}