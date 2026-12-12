package com.ebdp.dto;

import jakarta.validation.constraints.Size;

public record TechnicianProfileRequest(
        @Size(max = 100) String displayName,
        @Size(max = 1200) String description,
        @Size(max = 500) String specializations,
        @Size(max = 150) String workshopName,
        @Size(max = 500) String serviceAreas,
        @Size(max = 200) String availability
) {}