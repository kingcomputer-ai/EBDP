package com.ebdp.dto;

import com.ebdp.model.PaymentRecordStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRepairPaymentRequest(@NotNull PaymentRecordStatus status) {}