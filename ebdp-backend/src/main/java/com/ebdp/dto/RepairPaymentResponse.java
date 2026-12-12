package com.ebdp.dto;

import com.ebdp.model.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RepairPaymentResponse(Long id,Long repairRequestId,String requestTitle,
        BigDecimal amount,PaymentMethod method,String reference,PaymentRecordStatus status,
        LocalDateTime submittedAt,LocalDateTime reviewedAt,String customerUsername) {
    public static RepairPaymentResponse from(RepairPayment p){
        return new RepairPaymentResponse(p.getId(),p.getRepairRequest().getId(),p.getRepairRequest().getTitle(),
                p.getAmount(),p.getMethod(),p.getReference(),p.getStatus(),p.getSubmittedAt(),p.getReviewedAt(),
                p.getCustomer().getUsername());
    }
}