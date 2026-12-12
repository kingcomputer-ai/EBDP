package com.ebdp.repository;

import com.ebdp.model.PlatformNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PlatformNotificationRepository extends JpaRepository<PlatformNotification, Long> {
    List<PlatformNotification> findByUser_IdOrderByCreatedAtDesc(Long userId);
    Optional<PlatformNotification> findByIdAndUser_Id(Long id, Long userId);
}