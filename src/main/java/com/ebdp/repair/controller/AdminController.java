package com.ebdp.repair.controller;

import com.ebdp.repair.entity.RepairRequest;
import com.ebdp.repair.entity.Technician;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.ComplaintStatus;
import com.ebdp.repair.entity.enums.ModerationStatus;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.AdminService;
import com.ebdp.repair.service.ProfilePhotoService;
import com.ebdp.repair.service.RepairCategoryService;
import com.ebdp.repair.service.RepairRequestService;
import com.ebdp.repair.service.TechnicianDiscoveryService;
import com.ebdp.repair.service.UserService;
import com.ebdp.repair.service.VerificationDocumentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles all Administrator supervision, verification, category, complaint, review, and report pages.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final RepairCategoryService categoryService;
    private final RepairRequestService requestService;
    private final TechnicianDiscoveryService discoveryService;
    private final ProfilePhotoService profilePhotoService;
    private final VerificationDocumentService documentService;

    public AdminController(AdminService adminService,
                           UserService userService,
                           RepairCategoryService categoryService,
                           RepairRequestService requestService,
                           TechnicianDiscoveryService discoveryService,
                           ProfilePhotoService profilePhotoService,
                           VerificationDocumentService documentService) {
        this.adminService = adminService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.requestService = requestService;
        this.discoveryService = discoveryService;
        this.profilePhotoService = profilePhotoService;
        this.documentService = documentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.getDashboardStats());
        model.addAttribute("recentRequests", adminService.getAllRequests());
        model.addAttribute("technicians", adminService.getAllTechnicians());
        model.addAttribute("categoryStats", adminService.getCategoryStatistics());
        model.addAttribute("techPerformance", adminService.getTechnicianPerformance());
        return "admin/dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("account", userService.getUserById(user.getUserId()));
        return "admin/profile";
    }

    @PostMapping("/profile")
    public String updateOwnProfile(@AuthenticationPrincipal CustomUserDetails user,
                                   @RequestParam String fullName,
                                   @RequestParam String phone,
                                   @RequestParam(required = false) MultipartFile photo,
                                   RedirectAttributes redirectAttributes) {
        try {
            userService.updateBasicProfile(user.getUserId(), fullName, phone);
            if (photo != null && !photo.isEmpty()) profilePhotoService.updatePhoto(user.getUserId(), photo);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated.");
        } catch (IllegalArgumentException | IllegalStateException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/profile";
    }

    @PostMapping("/profile/password")
    public String changeOwnPassword(@AuthenticationPrincipal CustomUserDetails user,
                                    @RequestParam(required = false) String currentPassword,
                                    @RequestParam String newPassword,
                                    @RequestParam String confirmPassword,
                                    RedirectAttributes redirectAttributes) {
        try {
            userService.changePassword(user.getUserId(), currentPassword, newPassword, confirmPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/profile";
    }

    @GetMapping("/technicians")
    public String technicians(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) VerificationStatus status,
                              Model model) {
        model.addAttribute("technicians", adminService.searchTechnicians(keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        return "admin/technicians";
    }

    @GetMapping("/technicians/{id}")
    public String technicianDetail(@PathVariable Long id, Model model) {
        Technician tech = adminService.getTechnicianById(id);
        model.addAttribute("technician", tech);
        model.addAttribute("completedJobsCount", discoveryService.getCompletedJobsCount(id));
        model.addAttribute("averageRating", discoveryService.getAverageRating(id));
        model.addAttribute("reviews", discoveryService.getVisibleReviews(id));
        model.addAttribute("requests", requestService.getTechnicianAssignedRequests(id));
        return "admin/technician-detail";
    }

    @GetMapping("/technicians/{id}/document")
    public ResponseEntity<byte[]> viewTechnicianDocument(@PathVariable Long id) {
        var stored = documentService.loadVerificationDocument(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(stored.contentType()))
                .body(stored.bytes());
    }

    @PostMapping("/technicians/{id}/verify")
    public String verifyTechnician(@PathVariable Long id,
                                   @RequestParam VerificationStatus status,
                                   RedirectAttributes redirectAttributes) {
        adminService.verifyTechnician(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Technician verification updated to " + status + ".");
        return "redirect:/admin/technicians";
    }

    @PostMapping("/technicians/{id}/toggle-account")
    public String toggleTechnicianAccount(@PathVariable Long id,
                                          @AuthenticationPrincipal CustomUserDetails actor,
                                          RedirectAttributes redirectAttributes) {
        try {
            Technician tech = adminService.getTechnicianById(id);
            userService.toggleAccountStatus(tech.getUser().getId(), actor.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Technician account status updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/technicians";
    }

    @GetMapping("/users")
    public String users(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) RoleName role,
                        @RequestParam(required = false) AccountStatus status,
                        @AuthenticationPrincipal CustomUserDetails actor,
                        Model model) {
        model.addAttribute("users", userService.searchUsers(keyword, role, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedRole", role);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("currentUserId", actor != null ? actor.getUserId() : null);
        return "admin/users";
    }

    @PostMapping("/users/{id}/profile")
    public String updateUserProfile(@PathVariable Long id,
                                    @RequestParam String fullName,
                                    @RequestParam String phone,
                                    @RequestParam(required = false) MultipartFile photo,
                                    RedirectAttributes redirectAttributes) {
        try {
            userService.updateBasicProfile(id, fullName, phone);
            if (photo != null && !photo.isEmpty()) profilePhotoService.updatePhoto(id, photo);
            redirectAttributes.addFlashAttribute("successMessage", "User profile updated.");
        } catch (IllegalArgumentException | IllegalStateException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id,
                                   @AuthenticationPrincipal CustomUserDetails actor,
                                   RedirectAttributes redirectAttributes) {
        try {
            userService.toggleAccountStatus(id, actor != null ? actor.getUserId() : null);
            redirectAttributes.addFlashAttribute("successMessage", "User account status updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeUserRole(@PathVariable Long id,
                                 @RequestParam RoleName role,
                                 @AuthenticationPrincipal CustomUserDetails actor,
                                 RedirectAttributes redirectAttributes) {
        try {
            userService.changeUserRole(actor.getUserId(), id, role);
            redirectAttributes.addFlashAttribute("successMessage", "User role updated to " + role + ".");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/categories")
    public String categories(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("categories", categoryService.searchCategories(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("techCounts", categoryService.getPublicTechnicianCountsByCategory());
        model.addAttribute("reqCounts", categoryService.getRequestCountsByCategory());
        return "admin/categories";
    }

    @PostMapping("/categories")
    public String createCategory(@RequestParam String categoryName,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) String iconClass,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.createCategory(categoryName, description, iconClass);
            redirectAttributes.addFlashAttribute("successMessage", "Category created.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/update")
    public String updateCategory(@PathVariable Long id,
                                 @RequestParam String categoryName,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) String iconClass,
                                 @RequestParam(required = false) String imageUrl,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.updateCategory(id, categoryName, description, iconClass, imageUrl);
            redirectAttributes.addFlashAttribute("successMessage", "Category updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Category status updated.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/requests")
    public String requests(@RequestParam(required = false) String keyword,
                           @RequestParam(required = false) RepairStatus status,
                           Model model) {
        model.addAttribute("requests", adminService.searchRequests(keyword, status));
        model.addAttribute("appointments", adminService.getAllAppointments());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        return "admin/requests";
    }

    @GetMapping("/requests/{id}")
    public String requestDetail(@PathVariable Long id, Model model) {
        RepairRequest request = adminService.getRequestById(id);
        model.addAttribute("repairRequest", request);
        model.addAttribute("historyList", requestService.getHistory(id));
        model.addAttribute("estimates", requestService.getEstimates(id));
        model.addAttribute("appointments", requestService.getAppointmentsForRequest(id));
        model.addAttribute("messages", requestService.getMessages(id));
        model.addAttribute("payments", requestService.getPayments(id));
        return "admin/request-detail";
    }

    @GetMapping("/requests/{id}/image")
    public ResponseEntity<byte[]> viewRequestImage(@PathVariable Long id) {
        RepairRequest request = adminService.getRequestById(id);
        var stored = documentService.loadRequestProblemImage(request.getProblemImagePath());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(stored.contentType()))
                .body(stored.bytes());
    }

    @PostMapping("/requests/{id}/cancel")
    public String adminCancelRequest(@PathVariable Long id,
                                     @RequestParam(required = false) String reason,
                                     @AuthenticationPrincipal CustomUserDetails admin,
                                     RedirectAttributes redirectAttributes) {
        try {
            adminService.adminCancelRequest(id, admin.getUserId(), reason);
            redirectAttributes.addFlashAttribute("successMessage", "Request #" + id + " cancelled by administrator.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/requests/" + id;
    }

    @GetMapping("/complaints")
    public String complaints(Model model) {
        model.addAttribute("complaints", adminService.getAllComplaints());
        return "admin/complaints";
    }

    @PostMapping("/complaints/{id}/update")
    public String updateComplaint(@PathVariable Long id,
                                  @RequestParam ComplaintStatus status,
                                  @RequestParam(required = false) String adminNotes,
                                  RedirectAttributes redirectAttributes) {
        adminService.updateComplaint(id, status, adminNotes);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint updated.");
        return "redirect:/admin/complaints";
    }

    @GetMapping("/reviews")
    public String reviews(Model model) {
        model.addAttribute("reviews", adminService.getAllReviews());
        return "admin/reviews";
    }

    @PostMapping("/reviews/{id}/moderate")
    public String moderateReview(@PathVariable Long id,
                                 @RequestParam ModerationStatus status,
                                 RedirectAttributes redirectAttributes) {
        adminService.moderateReview(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Review moderation updated.");
        return "redirect:/admin/reviews";
    }

    @GetMapping("/payments")
    public String payments(Model model) {
        model.addAttribute("payments", adminService.getAllPayments());
        model.addAttribute("stats", adminService.getDashboardStats());
        return "admin/payments";
    }

    @PostMapping("/payments/{id}/confirm")
    public String confirmPayment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.confirmRecordedPayment(id);
        redirectAttributes.addFlashAttribute("successMessage", "Payment #" + id + " marked as CONFIRMED.");
        return "redirect:/admin/payments";
    }
}
