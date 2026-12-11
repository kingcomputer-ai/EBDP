package com.ebdp.controller;

import com.ebdp.dto.CategoryRequest;
import com.ebdp.dto.RejectRequest;
import com.ebdp.dto.ReportSummaryDto;
import com.ebdp.model.*;
import com.ebdp.repository.PlatformSettingsRepository;
import com.ebdp.service.BusinessService;
import com.ebdp.service.CategoryService;
import com.ebdp.service.ReviewService;
import com.ebdp.service.UserService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserService userService;
    private final BusinessService businessService;
    private final CategoryService categoryService;
    private final ReviewService reviewService;
    private final PlatformSettingsRepository settingsRepository;
    private final ObjectMapper objectMapper;

    public AdminController(UserService userService, BusinessService businessService,
                           CategoryService categoryService, ReviewService reviewService,
                           PlatformSettingsRepository settingsRepository, ObjectMapper objectMapper) {
        this.userService = userService;
        this.businessService = businessService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
        this.settingsRepository = settingsRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.countAllUsers());
        stats.put("totalBusinesses", businessService.countBusinesses());
        stats.put("pendingBusinesses", businessService.countByStatus(BusinessStatus.PENDING));
        stats.put("approvedBusinesses", businessService.countByStatus(BusinessStatus.APPROVED));
        stats.put("rejectedBusinesses", businessService.countByStatus(BusinessStatus.REJECTED));
        stats.put("totalCategories", categoryService.countCategories());
        stats.put("totalReviews", reviewService.countReviews());
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() { return ResponseEntity.ok(userService.getAllUsers()); }

    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        try { return ResponseEntity.ok(userService.toggleUserEnabled(id)); }
        catch (Exception e) { return error(e); }
    }

    @GetMapping("/businesses")
    public ResponseEntity<List<Business>> getBusinesses(@RequestParam(required = false) BusinessStatus status) {
        return ResponseEntity.ok(status == null ? businessService.getAllBusinesses() : businessService.getBusinessesByStatus(status));
    }

    @PutMapping("/businesses/{id}/approve")
    public ResponseEntity<?> approveBusiness(@PathVariable Long id) {
        try { return ResponseEntity.ok(businessService.approveBusiness(id)); }
        catch (Exception e) { return error(e); }
    }

    @PutMapping("/businesses/{id}/reject")
    public ResponseEntity<?> rejectBusiness(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        try { return ResponseEntity.ok(businessService.rejectBusiness(id, request.getReason())); }
        catch (Exception e) { return error(e); }
    }

    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@Valid @RequestBody CategoryRequest request) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request)); }
        catch (Exception e) { return error(e); }
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        try { return ResponseEntity.ok(categoryService.updateCategory(id, request)); }
        catch (Exception e) { return error(e); }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Category deleted successfully."));
        } catch (Exception e) { return error(e); }
    }

    @GetMapping("/reports")
    public ResponseEntity<ReportSummaryDto> getReports() {
        ReportSummaryDto dto = new ReportSummaryDto();
        dto.setTotalUsers(userService.countAllUsers());
        dto.setTotalCustomers(userService.countByRole(Role.CUSTOMER));
        dto.setTotalOwners(userService.countByRole(Role.OWNER));
        dto.setTotalAdmins(userService.countByRole(Role.ADMIN));
        dto.setTotalBusinesses(businessService.countBusinesses());
        dto.setApprovedBusinesses(businessService.countByStatus(BusinessStatus.APPROVED));
        dto.setPendingBusinesses(businessService.countByStatus(BusinessStatus.PENDING));
        dto.setRejectedBusinesses(businessService.countByStatus(BusinessStatus.REJECTED));
        dto.setTotalCategories(categoryService.countCategories());
        dto.setTotalReviews(reviewService.countReviews());
        Map<String, Long> categoryCountMap = categoryService.getAllCategories().stream()
                .collect(Collectors.toMap(Category::getName, c -> businessService.getAllBusinesses().stream()
                        .filter(b -> b.getCategory().getId().equals(c.getId())).count()));
        dto.setBusinessesByCategory(categoryCountMap);
        return ResponseEntity.ok(dto);
    }

    private Map<String, Object> defaultSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("platformName", "Ethiopian Business Digital Platform (EBDP)");
        settings.put("city", "Debre Birhan");
        settings.put("region", "Amhara Region, Ethiopia");
        settings.put("supportEmail", "support@ebdp.et");
        settings.put("supportPhone", "+251 11 681 2020");
        settings.put("requireAdminApproval", true);
        settings.put("allowDuplicateReviews", false);
        settings.put("minRating", 1);
        settings.put("maxRating", 5);
        settings.put("maintenanceMode", false);
        settings.put("feeEnabled", false);
        settings.put("feeType", "PERCENTAGE");
        settings.put("feeValue", 0);
        settings.put("telebirrEnabled", false);
        settings.put("cbeBirrEnabled", false);
        settings.put("paymentNotice", "Payment options will be available after merchant verification.");
        return settings;
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        try {
            Map<String, Object> settings = settingsRepository.findTopByOrderByIdAsc()
                    .map(row -> {
                        try { return objectMapper.readValue(row.getSettingsJson(), new TypeReference<Map<String, Object>>() {}); }
                        catch (Exception e) { throw new IllegalStateException("Saved platform settings could not be read.", e); }
                    }).orElseGet(this::defaultSettings);
            Map<String, Object> merged = defaultSettings();
            merged.putAll(settings);
            return ResponseEntity.ok(merged);
        } catch (Exception e) { return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage())); }
    }

    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody Map<String, Object> updates) {
        try {
            Map<String, Object> settings = defaultSettings();
            settingsRepository.findTopByOrderByIdAsc().ifPresent(row -> {
                try { settings.putAll(objectMapper.readValue(row.getSettingsJson(), new TypeReference<Map<String, Object>>() {})); }
                catch (Exception e) { throw new IllegalStateException("Saved platform settings could not be read.", e); }
            });

            for (String key : List.of("platformName", "city", "region", "supportEmail", "supportPhone",
                    "requireAdminApproval", "allowDuplicateReviews", "feeEnabled", "feeType", "feeValue",
                    "telebirrEnabled", "cbeBirrEnabled", "paymentNotice")) {
                if (updates.containsKey(key)) settings.put(key, updates.get(key));
            }

            String feeType = String.valueOf(settings.get("feeType"));
            if (!feeType.equals("PERCENTAGE") && !feeType.equals("FLAT")) {
                return ResponseEntity.badRequest().body(Map.of("message", "Fee type must be PERCENTAGE or FLAT."));
            }
            double feeValue = Double.parseDouble(String.valueOf(settings.get("feeValue")));
            if (!Double.isFinite(feeValue) || feeValue < 0 || (feeType.equals("PERCENTAGE") && feeValue > 100)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Fee must be non-negative; percentage fees cannot exceed 100%."));
            }
            settings.put("feeValue", feeValue);
            String json = objectMapper.writeValueAsString(settings);
            PlatformSettings row = settingsRepository.findTopByOrderByIdAsc().orElseGet(PlatformSettings::new);
            row.setSettingsJson(json);
            settingsRepository.save(row);
            return ResponseEntity.ok(Map.of("success", true, "message", "Platform settings saved successfully.", "settings", settings));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage() == null ? "Invalid settings." : e.getMessage()));
        }
    }

    private ResponseEntity<Map<String, Object>> error(Exception e) {
        return ResponseEntity.badRequest().body(Map.of("success", false, "message",
                e.getMessage() == null ? "Request failed." : e.getMessage()));
    }
}
