package com.ebdp.service;

import com.ebdp.dto.TechnicianProfileRequest;
import com.ebdp.dto.TechnicianProfileResponse;
import com.ebdp.model.Role;
import com.ebdp.model.TechnicianProfile;
import com.ebdp.model.User;
import com.ebdp.repository.TechnicianProfileRepository;
import com.ebdp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TechnicianProfileService {
    private final TechnicianProfileRepository profiles;
    private final UserRepository users;

    public TechnicianProfileService(TechnicianProfileRepository profiles, UserRepository users) {
        this.profiles = profiles;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public TechnicianProfileResponse getMyProfile(Long userId) {
        User user = requireTechnician(userId);
        return TechnicianProfileResponse.from(user, profiles.findByUserId(userId).orElse(null));
    }

    public TechnicianProfileResponse saveMyProfile(Long userId, TechnicianProfileRequest input) {
        User user = requireTechnician(userId);
        TechnicianProfile profile = profiles.findByUserId(userId).orElseGet(TechnicianProfile::new);
        profile.setUser(user);
        profile.setDisplayName(input.displayName());
        profile.setDescription(input.description());
        profile.setSpecializations(input.specializations());
        profile.setWorkshopName(input.workshopName());
        profile.setServiceAreas(input.serviceAreas());
        profile.setAvailability(input.availability());
        return TechnicianProfileResponse.from(user, profiles.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TechnicianProfileResponse> searchVerified(String query, String specialization, String area) {
        String q = clean(query), s = clean(specialization), a = clean(area);
        return users.findByRoleAndTechnicianVerifiedTrue(Role.TECHNICIAN).stream()
                .filter(User::isEnabled)
                .map(user -> TechnicianProfileResponse.from(user, profiles.findByUserId(user.getId()).orElse(null)))
                .filter(p -> q.isEmpty() || contains(p.displayName(), q) || contains(p.description(), q)
                        || contains(p.specializations(), q) || contains(p.serviceAreas(), q))
                .filter(p -> s.isEmpty() || contains(p.specializations(), s))
                .filter(p -> a.isEmpty() || contains(p.serviceAreas(), a))
                .toList();
    }

    private User requireTechnician(Long id) {
        User user = users.findById(id).orElseThrow(() -> new IllegalArgumentException("Technician account not found."));
        if (user.getRole() != Role.TECHNICIAN || !user.isEnabled()) {
            throw new IllegalStateException("An active technician account is required.");
        }
        return user;
    }

    private String clean(String value) { return value == null ? "" : value.trim().toLowerCase(Locale.ROOT); }
    private boolean contains(String value, String part) { return value != null && value.toLowerCase(Locale.ROOT).contains(part); }
}