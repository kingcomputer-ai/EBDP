package com.ebdp.dto;

import com.ebdp.model.RepairRequest;
import com.ebdp.model.RepairRequestStatus;
import com.ebdp.model.ServiceMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RepairRequestResponse(
        Long id,
        String category,
        String title,
        String description,
        ServiceMode serviceMode,
        String serviceAddress,
        String workshopName,
        LocalDateTime preferredDate,
        RepairRequestStatus status,
        BigDecimal estimatedCost,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RepairRequestResponse publicSummary(RepairRequest request) {
        return new RepairRequestResponse(request.getId(), request.getCategory(), request.getTitle(),
                request.getDescription(), request.getServiceMode(), null, null, request.getPreferredDate(),
                request.getStatus(), null, request.getCreatedAt(), request.getUpdatedAt());
    }

    public static RepairRequestResponse from(RepairRequest request) {
        return new RepairRequestResponse(
                request.getId(),
                request.getCategory(),
                request.getTitle(),
                request.getDescription(),
                request.getServiceMode(),
                request.getServiceAddress(),
                request.getWorkshopName(),
                request.getPreferredDate(),
                request.getStatus(),
                request.getEstimatedCost(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}
