package com.ebdp.repair.repository;

import com.ebdp.repair.entity.TechnicianService;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TechnicianServiceRepository extends JpaRepository<TechnicianService, Long> {
    List<TechnicianService> findByTechnicianId(Long technicianId);
    void deleteByTechnicianId(Long technicianId);
    long countByCategoryId(Long categoryId);
}
