package com.ebdp.controller;

import com.ebdp.dto.BusinessRequest;
import com.ebdp.dto.ServiceRequest;
import com.ebdp.model.Business;
import com.ebdp.model.Review;
import com.ebdp.model.ServiceItem;
import com.ebdp.model.User;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.BusinessService;
import com.ebdp.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner")
@PreAuthorize("hasRole('OWNER')")
public class OwnerController {

    private final BusinessService businessService;
    private final ReviewService reviewService;

    public OwnerController(BusinessService businessService, ReviewService reviewService) {
        this.businessService = businessService;
        this.reviewService = reviewService;
    }

    // Get all businesses owned by this user (including PENDING, APPROVED, REJECTED)
    @GetMapping("/businesses")
    public ResponseEntity<List<Business>> getMyBusinesses(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(businessService.getBusinessesByOwner(principal.getUser()));
    }

    // Get specific business by ID for owner
    @GetMapping("/businesses/{id}")
    public ResponseEntity<?> getBusinessById(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
        return businessService.getBusinessById(id)
                .map(business -> {
                    if (!business.getOwner().getId().equals(principal.getId())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied: Not your business.");
                    }
                    return ResponseEntity.ok(business);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // FR7: Register business (submitted as PENDING)
    @PostMapping("/businesses")
    public ResponseEntity<?> createBusiness(
            @Valid @RequestBody BusinessRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User owner = principal.getUser();
            Business created = businessService.createBusiness(request, owner);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // FR8: Edit business profile & resubmit if rejected (BR8)
    @PutMapping("/businesses/{id}")
    public ResponseEntity<?> updateBusiness(
            @PathVariable Long id,
            @Valid @RequestBody BusinessRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            Business updated = businessService.updateBusiness(id, request, principal.getUser());
            return ResponseEntity.ok(updated);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // FR8: Get services for owner's business
    @GetMapping("/businesses/{businessId}/services")
    public ResponseEntity<List<ServiceItem>> getServices(@PathVariable Long businessId) {
        return ResponseEntity.ok(businessService.getServicesByBusinessId(businessId));
    }

    // FR8: Add service
    @PostMapping("/businesses/{businessId}/services")
    public ResponseEntity<?> addService(
            @PathVariable Long businessId,
            @Valid @RequestBody ServiceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            ServiceItem item = businessService.addService(businessId, request, principal.getUser());
            return ResponseEntity.status(HttpStatus.CREATED).body(item);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // FR8: Edit service
    @PutMapping("/services/{serviceId}")
    public ResponseEntity<?> updateService(
            @PathVariable Long serviceId,
            @Valid @RequestBody ServiceRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            ServiceItem item = businessService.updateService(serviceId, request, principal.getUser());
            return ResponseEntity.ok(item);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // FR8: Delete service
    @DeleteMapping("/services/{serviceId}")
    public ResponseEntity<?> deleteService(
            @PathVariable Long serviceId,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            businessService.deleteService(serviceId, principal.getUser());
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("message", "Service deleted successfully.");
            return ResponseEntity.ok(res);
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // View customer reviews on owner's business
    @GetMapping("/businesses/{businessId}/reviews")
    public ResponseEntity<List<Review>> getBusinessReviews(@PathVariable Long businessId) {
        return ResponseEntity.ok(reviewService.getReviewsForBusiness(businessId));
    }
}
