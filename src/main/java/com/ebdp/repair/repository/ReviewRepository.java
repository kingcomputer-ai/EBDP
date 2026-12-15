package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Review;
import com.ebdp.repair.entity.enums.ModerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByRepairRequestId(Long repairRequestId);
    Optional<Review> findByRepairRequestId(Long repairRequestId);
    List<Review> findByTechnicianIdAndModerationStatusOrderByCreatedAtDesc(Long technicianId, ModerationStatus status);
    List<Review> findAllByOrderByCreatedAtDesc();

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.technician.id = :techId AND r.moderationStatus = 'VISIBLE'")
    Double findAverageRatingByTechnicianId(@Param("techId") Long technicianId);
}
