package com.ebdp.service;

import com.ebdp.dto.ReviewRequest;
import com.ebdp.model.*;
import com.ebdp.repository.BusinessRepository;
import com.ebdp.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BusinessRepository businessRepository;

    public ReviewService(ReviewRepository reviewRepository, BusinessRepository businessRepository) {
        this.reviewRepository = reviewRepository;
        this.businessRepository = businessRepository;
    }

    public List<Review> getReviewsForBusiness(Long businessId) {
        return reviewRepository.findByBusinessIdOrderByCreatedAtDesc(businessId);
    }

    public List<Review> getReviewsByCustomer(User customer) {
        return reviewRepository.findByCustomerOrderByCreatedAtDesc(customer);
    }

    public Optional<Review> getCustomerReviewForBusiness(Long businessId, Long customerId) {
        return reviewRepository.findByBusinessIdAndCustomerId(businessId, customerId);
    }

    @Transactional
    public Review submitReview(Long businessId, ReviewRequest request, User customer) {
        // BR3: Only registered customers may post reviews
        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalStateException("Only registered customers can submit reviews.");
        }

        // BR4: Ratings must be whole numbers from 1 to 5
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be a whole number between 1 and 5.");
        }

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new IllegalArgumentException("Business not found with id: " + businessId));

        // Can only review APPROVED businesses
        if (business.getStatus() != BusinessStatus.APPROVED) {
            throw new IllegalStateException("Reviews can only be submitted for approved businesses.");
        }

        // BR3: A customer may review a given business once
        if (reviewRepository.existsByBusinessIdAndCustomerId(businessId, customer.getId())) {
            throw new IllegalStateException("You have already submitted a review for this business.");
        }

        Review review = new Review(
                business,
                customer,
                request.getRating(),
                request.getComment()
        );

        return reviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(Long reviewId, User user) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review not found with id: " + reviewId));

        // Only the reviewer or an admin can delete
        if (user.getRole() != Role.ADMIN && !review.getCustomer().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to delete this review.");
        }

        reviewRepository.delete(review);
    }

    public long countReviews() {
        return reviewRepository.count();
    }
}
