package com.ebdp.repair.service;

import com.ebdp.repair.entity.ThemeSettings;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.ThemeSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * Manages Admin-controlled global themes with accessible color contrast.
 */
@Service
public class ThemeService {

    private final ThemeSettingsRepository themeRepository;

    public ThemeService(ThemeSettingsRepository themeRepository) {
        this.themeRepository = themeRepository;
    }

    public ThemeSettings getActiveTheme() {
        return themeRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> themeRepository.save(new ThemeSettings()));
    }

    @Transactional
    public ThemeSettings applyPreset(String preset) {
        ThemeSettings theme = getActiveTheme();
        switch (preset != null ? preset.toLowerCase() : "") {
            case "orange-navy" -> {
                theme.setThemeName("EBDP Orange & Navy");
                theme.setPrimaryColor("#f97316");
                theme.setPrimaryDarkColor("#ea580c");
                theme.setNavyColor("#13293d");
                theme.setBgColor("#f4f7fa");
                theme.setCardColor("#ffffff");
                theme.setTextColor("#1e293b");
            }
            case "teal-slate" -> {
                theme.setThemeName("Debre Berhan Teal & Slate");
                theme.setPrimaryColor("#1b7f8e");
                theme.setPrimaryDarkColor("#14626e");
                theme.setNavyColor("#0f172a");
                theme.setBgColor("#f1f5f9");
                theme.setCardColor("#ffffff");
                theme.setTextColor("#1e293b");
            }
            case "emerald-navy" -> {
                theme.setThemeName("Highland Emerald & Navy");
                theme.setPrimaryColor("#059669");
                theme.setPrimaryDarkColor("#047857");
                theme.setNavyColor("#13293d");
                theme.setBgColor("#f0fdf4");
                theme.setCardColor("#ffffff");
                theme.setTextColor("#1e293b");
            }
            default -> throw new BusinessRuleException("Unknown theme preset: " + preset);
        }
        theme.setUpdatedAt(LocalDateTime.now());
        return themeRepository.save(theme);
    }
}
