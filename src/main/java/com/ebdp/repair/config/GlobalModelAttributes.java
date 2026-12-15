package com.ebdp.repair.config;

import com.ebdp.repair.entity.RepairCategory;
import com.ebdp.repair.entity.ThemeSettings;
import com.ebdp.repair.service.RepairCategoryService;
import com.ebdp.repair.service.ThemeService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.List;
import java.util.Map;

/**
 * Supplies active repair categories, live verified technician counts,
 * and active Admin theme settings to every Thymeleaf page.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final RepairCategoryService categoryService;
    private final ThemeService themeService;

    public GlobalModelAttributes(RepairCategoryService categoryService,
                                 ThemeService themeService) {
        this.categoryService = categoryService;
        this.themeService = themeService;
    }

    @ModelAttribute("sidebarCategories")
    public List<RepairCategory> sidebarCategories() {
        return categoryService.getActiveCategories();
    }

    @ModelAttribute("sidebarCategoryCounts")
    public Map<Long, Long> sidebarCategoryCounts() {
        return categoryService.getPublicTechnicianCountsByCategory();
    }

    @ModelAttribute("activeTheme")
    public ThemeSettings activeTheme() {
        return themeService.getActiveTheme();
    }
}
