package com.ebdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendRepairMessageRequest(@NotBlank @Size(max=2000) String body) {}