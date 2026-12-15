package com.ebdp.repair.repository;

import com.ebdp.repair.entity.AdvertisementImpression;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdvertisementImpressionRepository extends JpaRepository<AdvertisementImpression, Long> {
    long countByAdvertisementId(Long advertisementId);
}
