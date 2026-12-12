package com.ebdp.dto;

import com.ebdp.model.RepairMessage;
import java.time.LocalDateTime;

public record RepairMessageResponse(Long id, Long repairRequestId, Long senderId,
        String senderUsername, Long recipientId, String body, LocalDateTime createdAt,
        LocalDateTime readAt) {
    public static RepairMessageResponse from(RepairMessage m) {
        return new RepairMessageResponse(m.getId(),m.getRepairRequest().getId(),m.getSender().getId(),
                m.getSender().getUsername(),m.getRecipient().getId(),m.getBody(),m.getCreatedAt(),m.getReadAt());
    }
}