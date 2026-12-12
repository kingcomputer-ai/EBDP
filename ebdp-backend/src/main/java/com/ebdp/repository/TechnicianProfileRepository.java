package com.ebdp.repository;

import com.ebdp.model.TechnicianProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TechnicianProfileRepository extends JpaRepository<TechnicianProfile, Long> {
    Optional<TechnicianProfile> findByUserId(Long userId);
}