package com.ebdp.repair.service;

import com.ebdp.repair.entity.Review;
import com.ebdp.repair.entity.Technician;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.ModerationStatus;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.RepairRequestRepository;
import com.ebdp.repair.repository.ReviewRepository;
import com.ebdp.repair.repository.TechnicianRepository;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;

/**
 * Public discovery and rating lookup for verified, active technicians.
 */
@Service
public class TechnicianDiscoveryService {

    private final TechnicianRepository technicianRepository;
    private final ReviewRepository reviewRepository;
    private final RepairRequestRepository requestRepository;

    public TechnicianDiscoveryService(TechnicianRepository technicianRepository,
                                      ReviewRepository reviewRepository,
                                      RepairRequestRepository requestRepository) {
        this.technicianRepository = technicianRepository;
        this.reviewRepository = reviewRepository;
        this.requestRepository = requestRepository;
    }

    public List<Technician> searchVerifiedTechnicians(Long categoryId, String keyword) {
        return searchVerifiedTechnicians(categoryId, keyword, null, "name");
    }

    public List<Technician> searchVerifiedTechnicians(Long categoryId, String keyword, Double minRating, String sort) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        List<Technician> results = technicianRepository.searchPublicTechnicians(
                VerificationStatus.VERIFIED,
                AccountStatus.ACTIVE,
                categoryId,
                cleanKeyword
        );

        if (minRating != null && minRating > 0) {
            results = results.stream()
                    .filter(t -> getAverageRating(t.getId()) >= minRating)
                    .toList();
        }

        if ("rating".equalsIgnoreCase(sort)) {
            results = results.stream()
                    .sorted(Comparator.comparingDouble((Technician t) -> getAverageRating(t.getId())).reversed())
                    .toList();
        } else if ("experience".equalsIgnoreCase(sort)) {
            results = results.stream()
                    .sorted(Comparator.comparingInt(Technician::getExperienceYears).reversed())
                    .toList();
        } else {
            // Sort in memory so PostgreSQL does not need to ORDER BY a non-selected
            // joined column in the DISTINCT technician query.
            results = results.stream()
                    .sorted(Comparator.comparing(
                            t -> t.getUser().getFullName(),
                            Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                    .toList();
        }
        return results;
    }

    public long getCompletedJobsCount(Long technicianId) {
        return requestRepository.countByTechnicianIdAndStatus(technicianId, RepairStatus.COMPLETED);
    }

    public Technician getVerifiedTechnicianOrThrow(Long technicianId) {
        Technician tech = technicianRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));
        if (!tech.isEligibleForPublicBooking()) {
            throw new ResourceNotFoundException("This technician is not currently available for public booking.");
        }
        return tech;
    }

    public List<Review> getVisibleReviews(Long technicianId) {
        return reviewRepository.findByTechnicianIdAndModerationStatusOrderByCreatedAtDesc(
                technicianId, ModerationStatus.VISIBLE);
    }

    public double getAverageRating(Long technicianId) {
        Double avg = reviewRepository.findAverageRatingByTechnicianId(technicianId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }
}
