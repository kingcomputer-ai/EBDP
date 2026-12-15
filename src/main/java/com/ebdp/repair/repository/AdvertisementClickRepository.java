package com.ebdp.repair.repository;

import com.ebdp.repair.entity.AdvertisementClick;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdvertisementClickRepository extends JpaRepository<AdvertisementClick, Long> {
    long countByAdvertisementId(Long advertisementId);
}
