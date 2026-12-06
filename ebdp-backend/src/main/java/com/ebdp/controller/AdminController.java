package com.ebdp.controller;

import com.ebdp.dto.CategoryRequest;
import com.ebdp.dto.RejectRequest;
import com.ebdp.dto.ReportSummaryDto;
import com.ebdp.model.*;
import com.ebdp.service.BusinessService;
import com.ebdp.service.CategoryService;
import com.ebdp.service.ReviewService;
import com.ebdp.service.UserService;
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

    public AdminController(UserService userService,
                           BusinessService businessService,
                           CategoryService categoryService,
                           ReviewService reviewService) {
        this.userService = userService;
        this.businessService = businessService;
        this.categoryService = categoryService;
        this.reviewService = reviewService;
    }

    // 1. Dashboard quick statistics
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

    // 2. FR10: Manage users
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        try {
            User updated = userService.toggleUserEnabled(id);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // 3. FR9: Manage businesses & review requests
    @GetMapping("/businesses")
    public ResponseEntity<List<Business>> getBusinesses(@RequestParam(required = false) BusinessStatus status) {
        if (status != null) {
            return ResponseEntity.ok(businessService.getBusinessesByStatus(status));
        }
        return ResponseEntity.ok(businessService.getAllBusinesses());
    }

    @PutMapping("/businesses/{id}/approve")
    public ResponseEntity<?> approveBusiness(@PathVariable Long id) {
        try {
            Business approved = businessService.approveBusiness(id);
            return ResponseEntity.ok(approved);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/businesses/{id}/reject")
    public ResponseEntity<?> rejectBusiness(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        try {
            Business rejected = businessService.rejectBusiness(id, request.getReason());
            return ResponseEntity.ok(rejected);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // 4. FR11: Manage categories (add, edit, delete)
    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(@Valid @RequestBody CategoryRequest request) {
        try {
            Category created = categoryService.createCategory(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        try {
            Category updated = categoryService.updateCategory(id, request);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("message", "Category deleted successfully.");
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // 5. Reports and Analytics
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

        // Count businesses by category
        Map<String, Long> categoryCountMap = categoryService.getAllCategories().stream()
                .collect(Collectors.toMap(
                        Category::getName,
                        c -> businessService.getAllBusinesses().stream()
                                .filter(b -> b.getCategory().getId().equals(c.getId()))
                                .count()
                ));
        dto.setBusinessesByCategory(categoryCountMap);

        return ResponseEntity.ok(dto);
    }

    // 6. Platform Settings
    private static final Map<String, Object> platformSettings = new HashMap<>();
    static {
        platformSettings.put("platformName", "Ethiopian Business Digital Platform (EBDP)");
        platformSettings.put("city", "Debre Birhan");
        platformSettings.put("region", "Amhara Region, Ethiopia");
        platformSettings.put("supportEmail", "support@ebdp.et");
        platformSettings.put("supportPhone", "+251 11 681 2020");
        platformSettings.put("requireAdminApproval", true);
        platformSettings.put("allowDuplicateReviews", false);
        platformSettings.put("minRating", 1);
        platformSettings.put("maxRating", 5);
        platformSettings.put("maintenanceMode", false);
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        return ResponseEntity.ok(new HashMap<>(platformSettings));
    }

    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody Map<String, Object> updates) {
        platformSettings.putAll(updates);
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("message", "Platform settings updated successfully!");
        res.put("settings", platformSettings);
        return ResponseEntity.ok(res);
    }
}
