package com.ebdp.controller;

import com.ebdp.dto.TechnicianVerificationResponse;
import com.ebdp.model.Role;
import com.ebdp.model.User;
import com.ebdp.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/technicians")
@PreAuthorize("hasRole('ADMIN')")
public class TechnicianVerificationController {
    private final UserRepository users;

    public TechnicianVerificationController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TechnicianVerificationResponse>> pending() {
        return ResponseEntity.ok(users.findByRoleAndTechnicianVerifiedFalse(Role.TECHNICIAN)
                .stream().map(TechnicianVerificationResponse::from).toList());
    }

    @GetMapping("/verified")
    public ResponseEntity<List<TechnicianVerificationResponse>> verified() {
        return ResponseEntity.ok(users.findByRoleAndTechnicianVerifiedTrue(Role.TECHNICIAN)
                .stream().map(TechnicianVerificationResponse::from).toList());
    }

    @PutMapping("/{technicianId}/verify")
    public ResponseEntity<?> verify(@PathVariable Long technicianId) {
        User technician = users.findById(technicianId).orElse(null);
        if (technician == null || technician.getRole() != Role.TECHNICIAN) {
            return ResponseEntity.notFound().build();
        }
        if (!technician.isEnabled()) {
            return ResponseEntity.badRequest().body(Map.of("success", false,
                    "message", "A disabled technician account cannot be verified."));
        }
        technician.setTechnicianVerified(true);
        users.save(technician);
        return ResponseEntity.ok(TechnicianVerificationResponse.from(technician));
    }

    @PutMapping("/{technicianId}/unverify")
    public ResponseEntity<?> unverify(@PathVariable Long technicianId) {
        User technician = users.findById(technicianId).orElse(null);
        if (technician == null || technician.getRole() != Role.TECHNICIAN) {
            return ResponseEntity.notFound().build();
        }
        technician.setTechnicianVerified(false);
        users.save(technician);
        return ResponseEntity.ok(TechnicianVerificationResponse.from(technician));
    }
}
