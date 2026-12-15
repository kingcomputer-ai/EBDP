package com.ebdp.repair.repository;

import com.ebdp.repair.entity.CommissionSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CommissionSettingsRepository extends JpaRepository<CommissionSettings, Long> {
    Optional<CommissionSettings> findTopByOrderByIdAsc();
}
