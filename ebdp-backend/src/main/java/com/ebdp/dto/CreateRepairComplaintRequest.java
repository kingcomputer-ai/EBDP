package com.ebdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRepairComplaintRequest(@NotBlank @Size(max=1500) String description) {}