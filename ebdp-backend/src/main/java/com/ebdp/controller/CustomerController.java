package com.ebdp.controller;

import com.ebdp.dto.ReviewRequest;
import com.ebdp.model.Review;
import com.ebdp.model.User;
import com.ebdp.security.UserPrincipal;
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
@RequestMapping("/api/customer")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final ReviewService reviewService;

    public CustomerController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // FR6: Submit rating and review
    @PostMapping("/businesses/{businessId}/reviews")
    public ResponseEntity<?> submitReview(
            @PathVariable Long businessId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            User customer = principal.getUser();
            Review review = reviewService.submitReview(businessId, request, customer);
            return ResponseEntity.status(HttpStatus.CREATED).body(review);
        } catch (IllegalArgumentException | IllegalStateException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Failed to submit review: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    // Customer dashboard: view all my submitted reviews
    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getMyReviews(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reviewService.getReviewsByCustomer(principal.getUser()));
    }

    // Check if customer has already reviewed a business
    @GetMapping("/businesses/{businessId}/has-reviewed")
    public ResponseEntity<?> hasReviewed(
            @PathVariable Long businessId,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean reviewed = reviewService.getCustomerReviewForBusiness(businessId, principal.getId()).isPresent();
        Map<String, Boolean> res = new HashMap<>();
        res.put("hasReviewed", reviewed);
        return ResponseEntity.ok(res);
    }

    // Delete customer's own review
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<?> deleteReview(
            @PathVariable Long reviewId,
            @AuthenticationPrincipal UserPrincipal principal) {
        try {
            reviewService.deleteReview(reviewId, principal.getUser());
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("message", "Review deleted successfully.");
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
