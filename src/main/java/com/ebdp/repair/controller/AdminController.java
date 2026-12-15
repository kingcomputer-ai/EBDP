package com.ebdp.repair.controller;

import com.ebdp.repair.entity.enums.ComplaintStatus;
import com.ebdp.repair.entity.enums.ModerationStatus;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.service.AdminService;
import com.ebdp.repair.service.RepairCategoryService;
import com.ebdp.repair.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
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

    public AdminController(AdminService adminService,
                           UserService userService,
                           RepairCategoryService categoryService) {
        this.adminService = adminService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.getDashboardStats());
        model.addAttribute("recentRequests", adminService.getAllRequests());
        model.addAttribute("technicians", adminService.getAllTechnicians());
        return "admin/dashboard";
    }

    @GetMapping("/technicians")
    public String technicians(Model model) {
        model.addAttribute("technicians", adminService.getAllTechnicians());
        return "admin/technicians";
    }

    @PostMapping("/technicians/{id}/verify")
    public String verifyTechnician(@PathVariable Long id,
                                   @RequestParam VerificationStatus status,
                                   RedirectAttributes redirectAttributes) {
        adminService.verifyTechnician(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Technician verification updated to " + status + ".");
        return "redirect:/admin/technicians";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleAccountStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "User account status updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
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

    @PostMapping("/categories/{id}/toggle")
    public String toggleCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Category status updated.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/requests")
    public String requests(Model model) {
        model.addAttribute("requests", adminService.getAllRequests());
        model.addAttribute("appointments", adminService.getAllAppointments());
        return "admin/requests";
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
}
