package com.ebdp.dto;

import com.ebdp.model.TechnicianProfile;
import com.ebdp.model.User;

public record TechnicianProfileResponse(
        Long id, String username, String displayName, String phone,
        String description, String specializations, String workshopName,
        String serviceAreas, String availability, boolean verified
) {
    public static TechnicianProfileResponse from(User user, TechnicianProfile profile) {
        return new TechnicianProfileResponse(user.getId(), user.getUsername(),
                profile == null || profile.getDisplayName() == null ? user.getUsername() : profile.getDisplayName(),
                user.getPhone(), profile == null ? null : profile.getDescription(),
                profile == null ? null : profile.getSpecializations(),
                profile == null ? null : profile.getWorkshopName(),
                profile == null ? null : profile.getServiceAreas(),
                profile == null ? null : profile.getAvailability(), user.isTechnicianVerified());
    }
}