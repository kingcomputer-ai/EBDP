package com.ebdp.repair.controller;

import com.ebdp.repair.dto.*;
import com.ebdp.repair.entity.Customer;
import com.ebdp.repair.entity.RepairRequest;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.ReviewRepository;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.*;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

/**
 * Handles all authenticated Customer features.
 */
@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final UserService userService;
    private final RepairRequestService requestService;
    private final RepairCategoryService categoryService;
    private final TechnicianDiscoveryService discoveryService;
    private final NotificationService notificationService;
    private final ReviewRepository reviewRepository;
    private final ProfilePhotoService profilePhotoService;
    private final VerificationDocumentService documentService;

    public CustomerController(UserService userService,
                              RepairRequestService requestService,
                              RepairCategoryService categoryService,
                              TechnicianDiscoveryService discoveryService,
                              NotificationService notificationService,
                              ReviewRepository reviewRepository,
                              ProfilePhotoService profilePhotoService,
                              VerificationDocumentService documentService) {
        this.userService = userService;
        this.requestService = requestService;
        this.categoryService = categoryService;
        this.discoveryService = discoveryService;
        this.notificationService = notificationService;
        this.reviewRepository = reviewRepository;
        this.profilePhotoService = profilePhotoService;
        this.documentService = documentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails user,
                            @RequestParam(required = false) String filter,
                            Model model) {
        Customer customer = userService.getCustomerByUserId(user.getUserId());
        List<RepairRequest> allRequests = requestService.getCustomerRequests(customer.getId());

        long pendingCount = allRequests.stream().filter(r -> r.getStatus() == RepairStatus.PENDING).count();
        long activeCount = allRequests.stream().filter(r -> !r.getStatus().isTerminal() && r.getStatus() != RepairStatus.PENDING).count();
        long completedCount = allRequests.stream().filter(r -> r.getStatus() == RepairStatus.COMPLETED).count();

        List<RepairRequest> displayedRequests = switch (filter != null ? filter.toLowerCase() : "") {
            case "pending" -> allRequests.stream().filter(r -> r.getStatus() == RepairStatus.PENDING).toList();
            case "active" -> allRequests.stream().filter(r -> !r.getStatus().isTerminal() && r.getStatus() != RepairStatus.PENDING).toList();
            case "completed" -> allRequests.stream().filter(r -> r.getStatus() == RepairStatus.COMPLETED).toList();
            default -> allRequests;
        };

        model.addAttribute("customer", customer);
        model.addAttribute("requests", displayedRequests);
        model.addAttribute("activeFilter", filter != null ? filter : "all");
        model.addAttribute("totalCount", allRequests.size());
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("unreadNotifications", notificationService.countUnread(user.getUserId()));
        model.addAttribute("appointments", requestService.getCustomerAppointments(customer.getId()));
        return "customer/dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        Customer customer = userService.getCustomerByUserId(user.getUserId());
        CustomerProfileDto dto = new CustomerProfileDto();
        dto.setFullName(customer.getUser().getFullName());
        dto.setPhone(customer.getUser().getPhone());
        dto.setAddress(customer.getAddress());
        dto.setProfileDetails(customer.getProfileDetails());
        model.addAttribute("profileDto", dto);
        model.addAttribute("email", customer.getUser().getEmail());
        model.addAttribute("profilePhotoPath", customer.getUser().getProfilePhotoPath());
        return "customer/profile";
    }

    @PostMapping("/profile/photo")
    public String updateProfilePhoto(@AuthenticationPrincipal CustomUserDetails user,
                                     @RequestParam("photo") MultipartFile photo,
                                     RedirectAttributes redirectAttributes) {
        try {
            profilePhotoService.updatePhoto(user.getUserId(), photo);
            redirectAttributes.addFlashAttribute("successMessage", "Profile photo updated.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails user,
                                @Valid @ModelAttribute("profileDto") CustomerProfileDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            Customer customer = userService.getCustomerByUserId(user.getUserId());
            model.addAttribute("email", customer.getUser().getEmail());
            model.addAttribute("profilePhotoPath", customer.getUser().getProfilePhotoPath());
            return "customer/profile";
        }
        try {
            userService.updateCustomerProfile(user.getUserId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails user,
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
        return "redirect:/customer/profile";
    }

    @GetMapping("/requests/new")
    public String newRequestForm(@RequestParam(required = false) Long technicianId,
                                 @RequestParam(required = false) Long categoryId,
                                 Model model) {
        RepairRequestCreateDto dto = new RepairRequestCreateDto();
        dto.setTechnicianId(technicianId);
        dto.setSelectedWorkshopTechnicianId(technicianId);
        dto.setCategoryId(categoryId);

        model.addAttribute("requestDto", dto);
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("technicians", discoveryService.searchVerifiedTechnicians(null, null));
        return "customer/request-new";
    }

    @PostMapping("/requests/new")
    public String createRequest(@AuthenticationPrincipal CustomUserDetails user,
                                @Valid @ModelAttribute("requestDto") RepairRequestCreateDto dto,
                                BindingResult result,
                                @RequestParam(value = "problemImage", required = false) MultipartFile problemImage,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getActiveCategories());
            model.addAttribute("technicians", discoveryService.searchVerifiedTechnicians(null, null));
            return "customer/request-new";
        }
        try {
            RepairRequest created = requestService.createRequest(user.getUserId(), dto, problemImage);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Repair request #" + created.getId() + " submitted!");
            return "redirect:/customer/requests/" + created.getId();
        } catch (IllegalArgumentException | IllegalStateException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.getActiveCategories());
            model.addAttribute("technicians", discoveryService.searchVerifiedTechnicians(null, null));
            return "customer/request-new";
        }
    }

    @GetMapping("/requests/{id}/image")
    public ResponseEntity<byte[]> viewRequestImage(@PathVariable Long id,
                                                   @AuthenticationPrincipal CustomUserDetails user) {
        RepairRequest request = requestService.getAuthorizedRequest(id, user.getUserId(), RoleName.CUSTOMER);
        var stored = documentService.loadRequestProblemImage(request.getProblemImagePath());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(stored.contentType()))
                .body(stored.bytes());
    }

    @PostMapping("/requests/{id}/edit")
    public String editPendingRequest(@PathVariable Long id,
                                     @ModelAttribute RepairRequestCreateDto dto,
                                     @AuthenticationPrincipal CustomUserDetails user,
                                     RedirectAttributes redirectAttributes) {
        try {
            requestService.updatePendingRequest(id, user.getUserId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Repair request updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @GetMapping("/requests/{id}")
    public String viewRequest(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              Model model) {
        RepairRequest request = requestService.getAuthorizedRequest(id, user.getUserId(), RoleName.CUSTOMER);
        model.addAttribute("repairRequest", request);
        model.addAttribute("technicians", discoveryService.searchVerifiedTechnicians(null, null));
        model.addAttribute("historyList", requestService.getHistory(id));
        model.addAttribute("estimates", requestService.getEstimates(id));
        model.addAttribute("appointments", requestService.getAppointmentsForRequest(id));
        model.addAttribute("messages", requestService.getMessages(id));
        model.addAttribute("payments", requestService.getPayments(id));
        model.addAttribute("existingReview", reviewRepository.findByRepairRequestId(id).orElse(null));
        model.addAttribute("reviewDto", new ReviewDto());
        model.addAttribute("paymentDto", new PaymentDto());
        return "customer/request-detail";
    }

    @PostMapping("/requests/{id}/cancel")
    public String cancelRequest(@PathVariable Long id,
                                @RequestParam(required = false) String reason,
                                @AuthenticationPrincipal CustomUserDetails user,
                                RedirectAttributes redirectAttributes) {
        try {
            requestService.cancelRequestByCustomer(id, user.getUserId(), reason);
            redirectAttributes.addFlashAttribute("successMessage", "Request cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @PostMapping("/requests/{id}/estimate/decide")
    public String decideEstimate(@PathVariable Long id,
                                 @RequestParam boolean accept,
                                 @AuthenticationPrincipal CustomUserDetails user,
                                 RedirectAttributes redirectAttributes) {
        try {
            requestService.decideEstimate(id, user.getUserId(), accept);
            redirectAttributes.addFlashAttribute("successMessage",
                    accept ? "Estimate confirmed! Technician can now start work." : "Estimate declined and request cancelled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @PostMapping("/requests/{id}/message")
    public String sendMessage(@PathVariable Long id,
                              @RequestParam String messageText,
                              @AuthenticationPrincipal CustomUserDetails user,
                              RedirectAttributes redirectAttributes) {
        try {
            requestService.sendMessage(id, user.getUserId(), messageText);
            redirectAttributes.addFlashAttribute("successMessage", "Message sent.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @PostMapping("/requests/{id}/review")
    public String submitReview(@PathVariable Long id,
                               @Valid @ModelAttribute("reviewDto") ReviewDto dto,
                               BindingResult result,
                               @AuthenticationPrincipal CustomUserDetails user,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please provide a valid rating (1-5) and comment.");
            return "redirect:/customer/requests/" + id;
        }
        try {
            requestService.submitReview(id, user.getUserId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Thank you for your review!");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @PostMapping("/requests/{id}/payment")
    public String recordPayment(@PathVariable Long id,
                                @Valid @ModelAttribute("paymentDto") PaymentDto dto,
                                BindingResult result,
                                @AuthenticationPrincipal CustomUserDetails user,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid payment amount and method.");
            return "redirect:/customer/requests/" + id;
        }
        try {
            requestService.recordPayment(id, user.getUserId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Payment information recorded.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @PostMapping("/requests/{id}/estimate/revise")
    public String reviseEstimate(@PathVariable Long id,
                                 @RequestParam(required = false) String reason,
                                 @AuthenticationPrincipal CustomUserDetails user,
                                 RedirectAttributes redirectAttributes) {
        try {
            requestService.requestEstimateRevision(id, user.getUserId(), reason);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Estimate revision requested. The technician can now submit an updated estimate.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customer/requests/" + id;
    }

    @GetMapping("/complaints")
    public String complaintsPage(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        Customer customer = userService.getCustomerByUserId(user.getUserId());
        model.addAttribute("complaints", requestService.getCustomerComplaints(customer.getId()));
        model.addAttribute("requests", requestService.getCustomerRequests(customer.getId()));
        model.addAttribute("complaintDto", new ComplaintDto());
        return "customer/complaints";
    }

    @PostMapping("/complaints")
    public String submitComplaint(@AuthenticationPrincipal CustomUserDetails user,
                                  @Valid @ModelAttribute("complaintDto") ComplaintDto dto,
                                  BindingResult result,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Subject and description are required.");
            return "redirect:/customer/complaints";
        }
        requestService.submitComplaint(user.getUserId(), dto);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint submitted for admin review.");
        return "redirect:/customer/complaints";
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("notifications", notificationService.getUserNotifications(user.getUserId()));
        return "customer/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead(@AuthenticationPrincipal CustomUserDetails user) {
        notificationService.markAllAsRead(user.getUserId());
        return "redirect:/customer/notifications";
    }
}
