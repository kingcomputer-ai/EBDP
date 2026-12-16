package com.ebdp.repair.controller;

import com.ebdp.repair.dto.CostEstimateDto;
import com.ebdp.repair.dto.TechnicianProfileDto;
import com.ebdp.repair.entity.RepairRequest;
import com.ebdp.repair.entity.Technician;
import com.ebdp.repair.entity.enums.AppointmentStatus;
import com.ebdp.repair.entity.enums.ModerationStatus;
import com.ebdp.repair.entity.enums.PaymentGatewayType;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.PaymentRepository;
import com.ebdp.repair.repository.ReviewRepository;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles all authenticated Technician features.
 */
@Controller
@RequestMapping("/technician")
public class TechnicianController {

    private final UserService userService;
    private final RepairRequestService requestService;
    private final RepairCategoryService categoryService;
    private final NotificationService notificationService;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;
    private final CommissionService commissionService;
    private final SubscriptionService subscriptionService;
    private final FeaturedListingService featuredListingService;
    private final ProfilePhotoService profilePhotoService;
    private final VerificationDocumentService documentService;

    public TechnicianController(UserService userService,
                                RepairRequestService requestService,
                                RepairCategoryService categoryService,
                                NotificationService notificationService,
                                PaymentRepository paymentRepository,
                                ReviewRepository reviewRepository,
                                CommissionService commissionService,
                                SubscriptionService subscriptionService,
                                FeaturedListingService featuredListingService,
                                ProfilePhotoService profilePhotoService,
                                VerificationDocumentService documentService) {
        this.userService = userService;
        this.requestService = requestService;
        this.categoryService = categoryService;
        this.notificationService = notificationService;
        this.paymentRepository = paymentRepository;
        this.reviewRepository = reviewRepository;
        this.commissionService = commissionService;
        this.subscriptionService = subscriptionService;
        this.featuredListingService = featuredListingService;
        this.profilePhotoService = profilePhotoService;
        this.documentService = documentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        Technician tech = userService.getTechnicianByUserId(user.getUserId());
        List<RepairRequest> assigned = requestService.getTechnicianAssignedRequests(tech.getId());
        List<RepairRequest> openRequests = tech.isEligibleForPublicBooking()
                ? requestService.getOpenPendingRequests()
                : List.of();

        long pendingCount = assigned.stream().filter(r -> r.getStatus() == RepairStatus.PENDING).count();
        long activeCount = assigned.stream().filter(r -> !r.getStatus().isTerminal() && r.getStatus() != RepairStatus.PENDING).count();
        long completedCount = assigned.stream().filter(r -> r.getStatus() == RepairStatus.COMPLETED).count();

        model.addAttribute("technician", tech);
        model.addAttribute("assignedRequests", assigned);
        model.addAttribute("openRequests", openRequests);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("totalEarnings", paymentRepository.sumEarningsByTechnicianId(tech.getId()));
        model.addAttribute("netCommissionEarnings", commissionService.getTechnicianNetEarnings(tech.getId()));
        model.addAttribute("commissionTransactions", commissionService.getTechnicianTransactions(tech.getId()));
        model.addAttribute("appointments", requestService.getTechnicianAppointments(tech.getId()));
        model.addAttribute("reviews", reviewRepository.findByTechnicianIdAndModerationStatusOrderByCreatedAtDesc(
                tech.getId(), ModerationStatus.VISIBLE));
        model.addAttribute("unreadNotifications", notificationService.countUnread(user.getUserId()));
        return "technician/dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        Technician tech = userService.getTechnicianByUserId(user.getUserId());
        TechnicianProfileDto dto = new TechnicianProfileDto();
        dto.setFullName(tech.getUser().getFullName());
        dto.setPhone(tech.getUser().getPhone());
        dto.setBio(tech.getBio());
        dto.setWorkshopName(tech.getWorkshopName());
        dto.setWorkshopAddress(tech.getWorkshopAddress());
        dto.setServiceArea(tech.getServiceArea());
        dto.setAvailability(tech.getAvailability());
        dto.setExperienceYears(tech.getExperienceYears());
        dto.setAvailable(tech.isAvailable());
        dto.setCategoryIds(tech.getSpecialties().stream().map(s -> s.getCategory().getId()).toList());

        model.addAttribute("profileDto", dto);
        model.addAttribute("technician", tech);
        model.addAttribute("profilePhotoPath", tech.getUser().getProfilePhotoPath());
        model.addAttribute("allCategories", categoryService.getActiveCategories());
        return "technician/profile";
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
        return "redirect:/technician/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails user,
                                @Valid @ModelAttribute("profileDto") TechnicianProfileDto dto,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            Technician technician = userService.getTechnicianByUserId(user.getUserId());
            model.addAttribute("technician", technician);
            model.addAttribute("profilePhotoPath", technician.getUser().getProfilePhotoPath());
            model.addAttribute("allCategories", categoryService.getActiveCategories());
            return "technician/profile";
        }
        try {
            userService.updateTechnicianProfile(user.getUserId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Technician profile and specialties updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/profile";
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
        return "redirect:/technician/profile";
    }

    @PostMapping("/profile/document")
    public String uploadVerificationDocument(@AuthenticationPrincipal CustomUserDetails user,
                                             @RequestParam("document") MultipartFile document,
                                             RedirectAttributes redirectAttributes) {
        try {
            documentService.uploadVerificationDocument(user.getUserId(), document);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Verification document uploaded for administrator review.");
        } catch (IllegalArgumentException | IllegalStateException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/profile";
    }

    @GetMapping("/documents/self")
    public ResponseEntity<byte[]> viewOwnDocument(@AuthenticationPrincipal CustomUserDetails user) {
        Technician tech = userService.getTechnicianByUserId(user.getUserId());
        var stored = documentService.loadVerificationDocument(tech.getId());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(stored.contentType()))
                .body(stored.bytes());
    }

    @GetMapping("/requests/{id}/image")
    public ResponseEntity<byte[]> viewRequestImage(@PathVariable Long id,
                                                   @AuthenticationPrincipal CustomUserDetails user) {
        RepairRequest request = requestService.getAuthorizedRequest(id, user.getUserId(), RoleName.TECHNICIAN);
        var stored = documentService.loadRequestProblemImage(request.getProblemImagePath());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(stored.contentType()))
                .body(stored.bytes());
    }

    @GetMapping("/requests/{id}")
    public String viewRequest(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              Model model) {
        RepairRequest request = requestService.getAuthorizedRequest(id, user.getUserId(), RoleName.TECHNICIAN);
        model.addAttribute("repairRequest", request);
        model.addAttribute("historyList", requestService.getHistory(id));
        model.addAttribute("estimates", requestService.getEstimates(id));
        model.addAttribute("appointments", requestService.getAppointmentsForRequest(id));
        model.addAttribute("messages", requestService.getMessages(id));
        model.addAttribute("estimateDto", new CostEstimateDto());
        return "technician/request-detail";
    }

    @PostMapping("/requests/{id}/accept")
    public String accept(@PathVariable Long id,
                         @AuthenticationPrincipal CustomUserDetails user,
                         RedirectAttributes redirectAttributes) {
        try {
            requestService.acceptRequest(id, user.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Request accepted! You can now send a cost estimate.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + id;
    }

    @PostMapping("/requests/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String reason,
                         @AuthenticationPrincipal CustomUserDetails user,
                         RedirectAttributes redirectAttributes) {
        try {
            requestService.rejectRequest(id, user.getUserId(), reason);
            redirectAttributes.addFlashAttribute("successMessage", "Request rejected.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + id;
    }

    @PostMapping("/requests/{id}/estimate")
    public String sendEstimate(@PathVariable Long id,
                               @Valid @ModelAttribute("estimateDto") CostEstimateDto dto,
                               BindingResult result,
                               @AuthenticationPrincipal CustomUserDetails user,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter valid labor and parts costs.");
            return "redirect:/technician/requests/" + id;
        }
        try {
            requestService.sendEstimate(id, user.getUserId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Cost estimate sent to customer.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + id;
    }

    @PostMapping("/requests/{id}/start")
    public String startRepair(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserDetails user,
                              RedirectAttributes redirectAttributes) {
        try {
            requestService.startRepair(id, user.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Repair status updated to IN_PROGRESS.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + id;
    }

    @PostMapping("/requests/{id}/complete")
    public String completeRepair(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails user,
                                 RedirectAttributes redirectAttributes) {
        try {
            requestService.completeRepair(id, user.getUserId());
            redirectAttributes.addFlashAttribute("successMessage", "Repair marked as COMPLETED!");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + id;
    }

    @PostMapping("/requests/{id}/appointment")
    public String addAppointment(@PathVariable Long id,
                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime scheduledDatetime,
                                 @RequestParam(required = false) String notes,
                                 @AuthenticationPrincipal CustomUserDetails user,
                                 RedirectAttributes redirectAttributes) {
        try {
            requestService.scheduleAppointment(id, user.getUserId(), scheduledDatetime, notes);
            redirectAttributes.addFlashAttribute("successMessage", "Appointment scheduled.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + id;
    }

    @PostMapping("/appointments/{apptId}/status")
    public String updateAppointment(@PathVariable Long apptId,
                                    @RequestParam AppointmentStatus status,
                                    @RequestParam Long requestId,
                                    @AuthenticationPrincipal CustomUserDetails user,
                                    RedirectAttributes redirectAttributes) {
        try {
            requestService.updateAppointmentStatus(apptId, user.getUserId(), status);
            redirectAttributes.addFlashAttribute("successMessage", "Appointment status updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/requests/" + requestId;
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
        return "redirect:/technician/requests/" + id;
    }

    @GetMapping("/notifications")
    public String notifications(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("notifications", notificationService.getUserNotifications(user.getUserId()));
        return "technician/notifications";
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead(@AuthenticationPrincipal CustomUserDetails user) {
        notificationService.markAllAsRead(user.getUserId());
        return "redirect:/technician/notifications";
    }

    @GetMapping("/monetization")
    public String monetization(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        Technician tech = userService.getTechnicianByUserId(user.getUserId());
        model.addAttribute("technician", tech);
        model.addAttribute("plans", subscriptionService.getActivePlans());
        model.addAttribute("activeSubscription", subscriptionService.getActiveSubscription(tech.getId()).orElse(null));
        model.addAttribute("subscriptionHistory", subscriptionService.getTechnicianHistory(tech.getId()));
        model.addAttribute("featuredCampaigns", featuredListingService.getTechnicianCampaigns(tech.getId()));
        return "technician/monetization";
    }

    @PostMapping("/subscriptions/subscribe")
    public String subscribe(@RequestParam Long planId,
                            @RequestParam(defaultValue = "false") boolean autoRenewConsent,
                            @RequestParam(defaultValue = "SANDBOX") PaymentGatewayType gatewayType,
                            @AuthenticationPrincipal CustomUserDetails user,
                            RedirectAttributes redirectAttributes) {
        try {
            var sub = subscriptionService.initiateSubscription(
                    user.getUserId(), planId, autoRenewConsent, gatewayType);
            redirectAttributes.addFlashAttribute("successMessage",
                    sub.getStatus().name().equals("ACTIVE")
                            ? "Subscription activated!"
                            : "Subscription created (Ref: " + sub.getPaymentTransactionRef()
                            + "). Please verify payment below to activate.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/monetization";
    }

    @PostMapping("/subscriptions/{id}/confirm")
    public String confirmSubscription(@PathVariable Long id,
                                      @RequestParam String providerReference,
                                      @AuthenticationPrincipal CustomUserDetails user,
                                      RedirectAttributes redirectAttributes) {
        try {
            subscriptionService.confirmSubscriptionPayment(id, user.getUserId(), providerReference);
            redirectAttributes.addFlashAttribute("successMessage", "Subscription payment verified and activated!");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/monetization";
    }

    @PostMapping("/featured/create")
    public String createFeatured(@RequestParam String campaignTitle,
                                 @RequestParam(defaultValue = "7") int durationDays,
                                 @RequestParam(defaultValue = "SANDBOX") PaymentGatewayType gatewayType,
                                 @AuthenticationPrincipal CustomUserDetails user,
                                 RedirectAttributes redirectAttributes) {
        try {
            var campaign = featuredListingService.createCampaign(
                    user.getUserId(), campaignTitle, durationDays, gatewayType);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Featured campaign created (Ref: " + campaign.getPaymentTransactionRef()
                            + "). Verify payment below to go live.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/monetization";
    }

    @PostMapping("/featured/{id}/confirm")
    public String confirmFeatured(@PathVariable Long id,
                                  @RequestParam String providerReference,
                                  @AuthenticationPrincipal CustomUserDetails user,
                                  RedirectAttributes redirectAttributes) {
        try {
            featuredListingService.confirmCampaignPayment(id, user.getUserId(), providerReference);
            redirectAttributes.addFlashAttribute("successMessage", "Featured listing payment verified and active!");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/technician/monetization";
    }
}
