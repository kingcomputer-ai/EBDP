package com.ebdp.repair.service;

import com.ebdp.repair.entity.RepairCategory;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.RepairCategoryRepository;
import com.ebdp.repair.repository.RepairRequestRepository;
import com.ebdp.repair.repository.TechnicianRepository;
import com.ebdp.repair.repository.TechnicianServiceRepository;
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
    private final TechnicianServiceRepository technicianServiceRepository;
    private final RepairRequestRepository repairRequestRepository;

    public RepairCategoryService(RepairCategoryRepository categoryRepository,
                                 TechnicianRepository technicianRepository,
                                 TechnicianServiceRepository technicianServiceRepository,
                                 RepairRequestRepository repairRequestRepository) {
        this.categoryRepository = categoryRepository;
        this.technicianRepository = technicianRepository;
        this.technicianServiceRepository = technicianServiceRepository;
        this.repairRequestRepository = repairRequestRepository;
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

    public List<RepairCategory> searchCategories(String keyword) {
        List<RepairCategory> all = getAllCategories();
        if (keyword == null || keyword.isBlank()) {
            return all;
        }
        String q = keyword.trim().toLowerCase();
        return all.stream()
                .filter(c -> c.getCategoryName().toLowerCase().contains(q)
                        || (c.getDescription() != null && c.getDescription().toLowerCase().contains(q)))
                .toList();
    }

    public Map<Long, Long> getRequestCountsByCategory() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (RepairCategory cat : getAllCategories()) {
            counts.put(cat.getId(), 0L);
        }
        for (Object[] row : repairRequestRepository.countRequestsByCategory()) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }

    public RepairCategory getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repair category not found"));
    }

    @Transactional
    public RepairCategory createCategory(String name, String description, String iconClass) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Category name is required.");
        }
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
    public RepairCategory updateCategory(Long categoryId, String name, String description, String iconClass, String imageUrl) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Category name is required.");
        }
        RepairCategory category = getById(categoryId);
        String trimmedName = name.trim();
        categoryRepository.findByCategoryNameIgnoreCase(trimmedName).ifPresent(existing -> {
            if (!existing.getId().equals(categoryId)) {
                throw new BusinessRuleException("A repair category with this name already exists.");
            }
        });
        category.setCategoryName(trimmedName);
        category.setDescription(description != null ? description.trim() : "");
        if (iconClass != null && !iconClass.isBlank()) {
            category.setIconClass(iconClass.trim());
        }
        if (imageUrl != null && !imageUrl.isBlank()) {
            String trimmedImg = imageUrl.trim();
            if (!trimmedImg.startsWith("/images/") && !trimmedImg.startsWith("https://")) {
                throw new BusinessRuleException("Category image URL must start with /images/ or https://");
            }
            category.setImageUrl(trimmedImg);
        }
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        RepairCategory category = getById(categoryId);
        long techRefs = technicianServiceRepository.countByCategoryId(categoryId);
        long reqRefs = repairRequestRepository.countByCategoryId(categoryId);
        if (techRefs > 0 || reqRefs > 0) {
            throw new BusinessRuleException(
                    "Cannot delete category in use by technicians or repair requests. Deactivate it instead.");
        }
        categoryRepository.delete(category);
    }

    @Transactional
    public void toggleActive(Long categoryId) {
        RepairCategory category = getById(categoryId);
        category.setActive(!category.isActive());
        categoryRepository.save(category);
    }
}
