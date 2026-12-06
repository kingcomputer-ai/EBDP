package com.ebdp.controller;

import com.ebdp.model.Business;
import com.ebdp.model.BusinessStatus;
import com.ebdp.model.Review;
import com.ebdp.model.ServiceItem;
import com.ebdp.service.BusinessService;
import com.ebdp.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;
    private final ReviewService reviewService;

    public BusinessController(BusinessService businessService, ReviewService reviewService) {
        this.businessService = businessService;
        this.reviewService = reviewService;
    }

    // Public search & filter: FR3 (Search by keyword), FR4 (Filter by category)
    @GetMapping
    public ResponseEntity<List<Business>> getApprovedBusinesses(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(businessService.getApprovedBusinesses(categoryId, query));
    }

    // FR5: View business details
    @GetMapping("/{id}")
    public ResponseEntity<?> getBusinessDetails(@PathVariable Long id) {
        return businessService.getBusinessById(id)
                .map(business -> {
                    // Public can only view APPROVED businesses (BR1)
                    if (business.getStatus() != BusinessStatus.APPROVED) {
                        return ResponseEntity.status(403).body("This business is currently pending or not approved.");
                    }
                    return ResponseEntity.ok(business);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // FR5: View services of a business
    @GetMapping("/{id}/services")
    public ResponseEntity<List<ServiceItem>> getBusinessServices(@PathVariable Long id) {
        return ResponseEntity.ok(businessService.getServicesByBusinessId(id));
    }

    // FR5: View reviews of a business
    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<Review>> getBusinessReviews(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReviewsForBusiness(id));
    }
}
