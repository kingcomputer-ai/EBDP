package com.ebdp.service;

import com.ebdp.dto.CreateRepairReviewRequest;
import com.ebdp.dto.RepairReviewResponse;
import com.ebdp.model.*;
import com.ebdp.repository.RepairRequestRepository;
import com.ebdp.repository.RepairReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RepairReviewService {
    private final RepairRequestRepository requests;
    private final RepairReviewRepository reviews;
    public RepairReviewService(RepairRequestRepository requests, RepairReviewRepository reviews) {
        this.requests = requests; this.reviews = reviews;
    }

    public RepairReviewResponse create(Long customerId, Long requestId, CreateRepairReviewRequest input) {
        RepairRequest request = requests.findByIdAndCustomer_Id(requestId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.COMPLETED || request.getTechnician() == null) {
            throw new IllegalStateException("A review can be submitted only after the assigned technician completes the repair.");
        }
        if (reviews.findByRepairRequest_Id(requestId).isPresent()) {
            throw new IllegalStateException("A review has already been submitted for this repair.");
        }
        RepairReview review = new RepairReview();
        review.setRepairRequest(request);
        review.setCustomer(request.getCustomer());
        review.setTechnician(request.getTechnician());
        review.setRating(input.rating());
        review.setComment(input.comment() == null ? null : input.comment().trim());
        return RepairReviewResponse.from(reviews.save(review));
    }

    @Transactional(readOnly = true)
    public List<RepairReviewResponse> technicianReviews(Long technicianId) {
        return reviews.findByTechnician_IdOrderByCreatedAtDesc(technicianId)
                .stream().map(RepairReviewResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairReviewResponse> publicTechnicianReviews(Long technicianId) {
        return reviews.findByTechnician_IdAndApprovedTrueOrderByCreatedAtDesc(technicianId)
                .stream().map(RepairReviewResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairReviewResponse> pendingModeration() {
        return reviews.findByApprovedFalseOrderByCreatedAtDesc()
                .stream().map(RepairReviewResponse::from).toList();
    }

    public RepairReviewResponse moderate(Long reviewId, boolean approved) {
        RepairReview review = reviews.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review was not found."));
        review.setApproved(approved);
        return RepairReviewResponse.from(review);
    }
}