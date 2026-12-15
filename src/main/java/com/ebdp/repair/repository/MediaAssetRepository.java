package com.ebdp.repair.repository;

import com.ebdp.repair.entity.MediaAsset;
import com.ebdp.repair.entity.enums.MediaModerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, Long> {
    List<MediaAsset> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    List<MediaAsset> findAllByOrderByCreatedAtDesc();
    List<MediaAsset> findByModerationStatusAndPubliclyVisibleTrueOrderByCreatedAtDesc(MediaModerationStatus status);
}
