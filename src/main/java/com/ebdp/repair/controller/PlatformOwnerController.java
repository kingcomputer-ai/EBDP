package com.ebdp.repair.controller;

import com.ebdp.repair.entity.Advertisement;
import com.ebdp.repair.entity.enums.AdPlacement;
import com.ebdp.repair.entity.enums.PaymentPurpose;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.CommissionTransactionRepository;
import com.ebdp.repair.repository.RepairRequestRepository;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dedicated controller for PLATFORM_OWNER financial & revenue management.
 * Separated from ordinary ADMIN permissions.
 */
@Controller
@RequestMapping("/owner")
public class PlatformOwnerController {

    private final CommissionService commissionService;
    private final CommissionTransactionRepository commissionRepo;
    private final SubscriptionService subscriptionService;
    private final FeaturedListingService featuredListingService;
    private final AdvertisementService advertisementService;
    private final PaymentService paymentService;
    private final RepairRequestRepository repairRequestRepository;
    private final UserService userService;
    private final ProfilePhotoService profilePhotoService;

    public PlatformOwnerController(CommissionService commissionService,
                                   CommissionTransactionRepository commissionRepo,
                                   SubscriptionService subscriptionService,
                                   FeaturedListingService featuredListingService,
                                   AdvertisementService advertisementService,
                                   PaymentService paymentService,
                                   RepairRequestRepository repairRequestRepository,
                                   UserService userService,
                                   ProfilePhotoService profilePhotoService) {
        this.commissionService = commissionService;
        this.commissionRepo = commissionRepo;
        this.subscriptionService = subscriptionService;
        this.featuredListingService = featuredListingService;
        this.advertisementService = advertisementService;
        this.paymentService = paymentService;
        this.repairRequestRepository = repairRequestRepository;
        this.userService = userService;
        this.profilePhotoService = profilePhotoService;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("account", userService.getUserById(user.getUserId()));
        return "owner/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails user,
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
        return "redirect:/owner/profile";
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
        return "redirect:/owner/profile";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                            Model model) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        BigDecimal commissionRev = (start != null && end != null)
                ? commissionRepo.sumCommissionsBetween(start, end)
                : commissionService.getTotalCommissionRevenue();
        BigDecimal subscriptionRev = (start != null && end != null)
                ? paymentService.getConfirmedRevenueBetween(PaymentPurpose.SUBSCRIPTION, start, end)
                : paymentService.getConfirmedRevenue(PaymentPurpose.SUBSCRIPTION);
        BigDecimal featuredRev = (start != null && end != null)
                ? paymentService.getConfirmedRevenueBetween(PaymentPurpose.FEATURED_LISTING, start, end)
                : paymentService.getConfirmedRevenue(PaymentPurpose.FEATURED_LISTING);
        BigDecimal adRev = (start != null && end != null)
                ? paymentService.getConfirmedRevenueBetween(PaymentPurpose.ADVERTISEMENT, start, end)
                : paymentService.getConfirmedRevenue(PaymentPurpose.ADVERTISEMENT);

        BigDecimal totalPlatformRevenue = commissionRev.add(subscriptionRev).add(featuredRev).add(adRev);

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("totalPlatformRevenue", totalPlatformRevenue);
        model.addAttribute("totalCommissionRevenue", commissionRev);
        model.addAttribute("subscriptionRevenue", subscriptionRev);
        model.addAttribute("featuredRevenue", featuredRev);
        model.addAttribute("adRevenue", adRev);

        model.addAttribute("completedRepairsCount", repairRequestRepository.countByStatus(RepairStatus.COMPLETED));
        model.addAttribute("activeSubscriptionsCount", subscriptionService.countActiveSubscriptions());
        model.addAttribute("activeFeaturedCount", featuredListingService.countActiveCampaigns());
        model.addAttribute("activeAdsCount", advertisementService.countActiveAds());

        model.addAttribute("commissionSettings", commissionService.getCurrentSettings());
        model.addAttribute("subscriptionPlans", subscriptionService.getAllPlans());
        model.addAttribute("commissionTransactions",
                (start != null && end != null)
                        ? commissionRepo.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end)
                        : commissionService.getAllTransactions());
        model.addAttribute("paymentTransactions", paymentService.getAllTransactions());
        model.addAttribute("pendingPayments", paymentService.getPendingTransactions());
        model.addAttribute("auditLogs", commissionService.getAuditLogs());
        return "owner/dashboard";
    }

    @PostMapping("/commission-settings")
    public String updateCommissionSettings(@RequestParam BigDecimal commissionPercent,
                                           @RequestParam(defaultValue = "false") boolean includeTravelFee,
                                           @AuthenticationPrincipal CustomUserDetails user,
                                           RedirectAttributes redirectAttributes) {
        try {
            commissionService.updateSettings(user.getUserId(), commissionPercent, includeTravelFee);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Commission settings updated to " + commissionPercent + "%.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/dashboard";
    }

    @PostMapping("/plans/{id}/update")
    public String updatePlan(@PathVariable Long id,
                             @RequestParam BigDecimal price,
                             @RequestParam int durationDays,
                             @RequestParam String benefits,
                             @AuthenticationPrincipal CustomUserDetails user,
                             RedirectAttributes redirectAttributes) {
        try {
            subscriptionService.updatePlan(user.getUserId(), id, price, durationDays, benefits);
            redirectAttributes.addFlashAttribute("successMessage", "Subscription plan updated.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/dashboard";
    }

    @GetMapping("/ads")
    public String adsManagement(Model model) {
        List<Advertisement> ads = advertisementService.getAllAds();
        Map<Long, Long> impressions = new LinkedHashMap<>();
        Map<Long, Long> clicks = new LinkedHashMap<>();
        for (Advertisement ad : ads) {
            impressions.put(ad.getId(), advertisementService.getImpressionCount(ad.getId()));
            clicks.put(ad.getId(), advertisementService.getClickCount(ad.getId()));
        }
        model.addAttribute("ads", ads);
        model.addAttribute("impressions", impressions);
        model.addAttribute("clicks", clicks);
        return "owner/ads";
    }

    @PostMapping("/ads")
    public String createAd(@RequestParam String advertiserName,
                           @RequestParam String title,
                           @RequestParam String imageUrl,
                           @RequestParam String destinationUrl,
                           @RequestParam AdPlacement placement,
                           @RequestParam BigDecimal price,
                           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime startDate,
                           @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endDate,
                           @RequestParam(defaultValue = "false") boolean approved,
                           @AuthenticationPrincipal CustomUserDetails user,
                           RedirectAttributes redirectAttributes) {
        try {
            advertisementService.createAdvertisement(user.getUserId(), advertiserName, title, imageUrl,
                    destinationUrl, placement, price, startDate, endDate, approved);
            redirectAttributes.addFlashAttribute("successMessage", "Advertisement created.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/ads";
    }

    @PostMapping("/ads/{id}/toggle")
    public String toggleAd(@PathVariable Long id,
                           @RequestParam boolean active,
                           @RequestParam boolean approved,
                           @AuthenticationPrincipal CustomUserDetails user,
                           RedirectAttributes redirectAttributes) {
        advertisementService.toggleStatus(user.getUserId(), id, active, approved);
        redirectAttributes.addFlashAttribute("successMessage", "Advertisement status updated.");
        return "redirect:/owner/ads";
    }

    @PostMapping("/ads/{id}/confirm-payment")
    public String confirmAdPayment(@PathVariable Long id,
                                   @RequestParam String providerReference,
                                   @AuthenticationPrincipal CustomUserDetails user,
                                   RedirectAttributes redirectAttributes) {
        try {
            advertisementService.confirmAdPayment(id, user.getUserId(), providerReference);
            redirectAttributes.addFlashAttribute("successMessage", "Advertisement payment verified & approved!");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/owner/ads";
    }
}
