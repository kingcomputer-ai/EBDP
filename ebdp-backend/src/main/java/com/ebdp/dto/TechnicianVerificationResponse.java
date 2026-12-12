package com.ebdp.dto;

import com.ebdp.model.User;

public record TechnicianVerificationResponse(
        Long id,
        String username,
        String email,
        String phone,
        boolean verified
) {
    public static TechnicianVerificationResponse from(User user) {
        return new TechnicianVerificationResponse(user.getId(), user.getUsername(),
                user.getEmail(), user.getPhone(), user.isTechnicianVerified());
    }
}
