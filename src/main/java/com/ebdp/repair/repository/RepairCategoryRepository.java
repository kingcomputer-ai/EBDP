package com.ebdp.repair.repository;

import com.ebdp.repair.entity.RepairCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RepairCategoryRepository extends JpaRepository<RepairCategory, Long> {
    List<RepairCategory> findByActiveTrueOrderByCategoryNameAsc();
    List<RepairCategory> findAllByOrderByCategoryNameAsc();
    Optional<RepairCategory> findByCategoryNameIgnoreCase(String categoryName);
}
