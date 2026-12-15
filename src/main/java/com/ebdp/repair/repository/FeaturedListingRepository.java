package com.ebdp.repair.repository;

import com.ebdp.repair.entity.FeaturedListing;
import com.ebdp.repair.entity.enums.CampaignStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface FeaturedListingRepository extends JpaRepository<FeaturedListing, Long> {
    List<FeaturedListing> findByTechnicianIdOrderByCreatedAtDesc(Long technicianId);
    List<FeaturedListing> findByStatusAndExpiryDateAfterOrderByStartDateDesc(CampaignStatus status, LocalDateTime now);
    List<FeaturedListing> findByStatusAndExpiryDateBefore(CampaignStatus status, LocalDateTime now);
    long countByStatus(CampaignStatus status);
    List<FeaturedListing> findAllByOrderByCreatedAtDesc();
}
