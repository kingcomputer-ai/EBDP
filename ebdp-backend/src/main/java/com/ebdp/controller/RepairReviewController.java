package com.ebdp.controller;

import com.ebdp.dto.CreateRepairReviewRequest;
import com.ebdp.dto.RepairReviewResponse;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.RepairReviewService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RepairReviewController {
    private final RepairReviewService service;
    public RepairReviewController(RepairReviewService service) { this.service = service; }

    @PostMapping("/customer/repair-requests/{requestId}/review")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RepairReviewResponse create(@AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long requestId, @Valid @RequestBody CreateRepairReviewRequest request) {
        return service.create(principal.getId(), requestId, request);
    }


    @GetMapping("/customer/technicians/{technicianId}/reviews")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<RepairReviewResponse> publicTechnicianReviews(@PathVariable Long technicianId) {
        return service.publicTechnicianReviews(technicianId);
    }


    @GetMapping("/admin/repair-reviews/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RepairReviewResponse> pendingModeration() {
        return service.pendingModeration();
    }

    @PutMapping("/admin/repair-reviews/{reviewId}/moderation")
    @PreAuthorize("hasRole('ADMIN')")
    public RepairReviewResponse moderate(@PathVariable Long reviewId,
            @RequestBody java.util.Map<String, Boolean> body) {
        Boolean approved = body.get("approved");
        if (approved == null) throw new IllegalArgumentException("The approved field is required.");
        return service.moderate(reviewId, approved);
    }

    @GetMapping("/technician/reviews")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public List<RepairReviewResponse> myReviews(@AuthenticationPrincipal UserPrincipal principal) {
        return service.technicianReviews(principal.getId());
    }
}