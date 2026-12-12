package com.ebdp.controller;

import com.ebdp.dto.TechnicianProfileRequest;
import com.ebdp.dto.TechnicianProfileResponse;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.TechnicianProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class TechnicianProfileController {
    private final TechnicianProfileService service;

    public TechnicianProfileController(TechnicianProfileService service) { this.service = service; }

    @GetMapping("/api/technician/profile")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<TechnicianProfileResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(service.getMyProfile(principal.getId()));
    }

    @PutMapping("/api/technician/profile")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<TechnicianProfileResponse> saveMyProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody TechnicianProfileRequest request) {
        return ResponseEntity.ok(service.saveMyProfile(principal.getId(), request));
    }

    @GetMapping("/api/customer/technicians")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<java.util.List<TechnicianProfileResponse>> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String area) {
        return ResponseEntity.ok(service.searchVerified(query, specialization, area));
    }
}