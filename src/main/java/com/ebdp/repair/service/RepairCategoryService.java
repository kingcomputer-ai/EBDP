package com.ebdp.repair.service;

import com.ebdp.repair.entity.RepairCategory;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.RepairCategoryRepository;
import com.ebdp.repair.repository.TechnicianRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the repair categories and live verified technician counts per category.
 */
@Service
public class RepairCategoryService {

    private final RepairCategoryRepository categoryRepository;
    private final TechnicianRepository technicianRepository;

    public RepairCategoryService(RepairCategoryRepository categoryRepository,
                                 TechnicianRepository technicianRepository) {
        this.categoryRepository = categoryRepository;
        this.technicianRepository = technicianRepository;
    }

    /**
     * Returns a map of categoryId -> number of active, verified, available technicians.
     */
    public Map<Long, Long> getPublicTechnicianCountsByCategory() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (RepairCategory cat : getActiveCategories()) {
            counts.put(cat.getId(), 0L);
        }
        List<Object[]> rows = technicianRepository.countPublicTechniciansByCategory(
                VerificationStatus.VERIFIED, AccountStatus.ACTIVE);
        for (Object[] row : rows) {
            Long catId = (Long) row[0];
            Long count = (Long) row[1];
            counts.put(catId, count);
        }
        return counts;
    }

    public List<RepairCategory> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByCategoryNameAsc();
    }

    public List<RepairCategory> getAllCategories() {
        return categoryRepository.findAllByOrderByCategoryNameAsc();
    }

    public RepairCategory getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repair category not found"));
    }

    @Transactional
    public RepairCategory createCategory(String name, String description, String iconClass) {
        if (categoryRepository.findByCategoryNameIgnoreCase(name.trim()).isPresent()) {
            throw new BusinessRuleException("A repair category with this name already exists.");
        }
        RepairCategory category = new RepairCategory(
                name.trim(),
                description != null ? description.trim() : "",
                (iconClass != null && !iconClass.isBlank()) ? iconClass.trim() : "bi-tools",
                "/images/cat-other.svg"
        );
        return categoryRepository.save(category);
    }

    @Transactional
    public void toggleActive(Long categoryId) {
        RepairCategory category = getById(categoryId);
        category.setActive(!category.isActive());
        categoryRepository.save(category);
    }
}
