package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Advertisement;
import com.ebdp.repair.entity.enums.AdPlacement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {
    List<Advertisement> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT a FROM Advertisement a
            WHERE a.active = true
              AND a.approved = true
              AND a.placement = :placement
              AND a.startDate <= :now
              AND a.endDate >= :now
            ORDER BY a.createdAt DESC
            """)
    List<Advertisement> findActiveApprovedAds(@Param("placement") AdPlacement placement, @Param("now") LocalDateTime now);

    @Query("""
            SELECT COUNT(a) FROM Advertisement a
            WHERE a.active = true AND a.approved = true AND a.startDate <= :now AND a.endDate >= :now
            """)
    long countActiveAds(@Param("now") LocalDateTime now);
}
