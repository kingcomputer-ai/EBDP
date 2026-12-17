package com.ebdp.repair.controller;

import com.ebdp.repair.dto.RegisterRequestDto;
import com.ebdp.repair.entity.Review;
import com.ebdp.repair.entity.Technician;
import com.ebdp.repair.entity.enums.AdPlacement;
import com.ebdp.repair.entity.enums.ModerationStatus;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.*;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.AdvertisementService;
import com.ebdp.repair.service.FeaturedListingService;
import com.ebdp.repair.service.RepairCategoryService;
import com.ebdp.repair.service.TechnicianDiscoveryService;
import com.ebdp.repair.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles public pages: Home (with live DB stats & reviews), About, Contact,
 * Technician Search, Public Profile, Login, Registration, and Dashboard routing.
 */
@Controller
public class PublicController {

    private final RepairCategoryService categoryService;
    private final TechnicianDiscoveryService discoveryService;
    private final UserService userService;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final RepairRequestRepository requestRepository;
    private final ReviewRepository reviewRepository;
    private final FeaturedListingService featuredListingService;
    private final AdvertisementService advertisementService;

    public PublicController(RepairCategoryService categoryService,
                            TechnicianDiscoveryService discoveryService,
                            UserService userService,
                            CustomerRepository customerRepository,
                            TechnicianRepository technicianRepository,
                            RepairRequestRepository requestRepository,
                            ReviewRepository reviewRepository,
                            FeaturedListingService featuredListingService,
                            AdvertisementService advertisementService) {
        this.categoryService = categoryService;
        this.discoveryService = discoveryService;
        this.userService = userService;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
        this.requestRepository = requestRepository;
        this.reviewRepository = reviewRepository;
        this.featuredListingService = featuredListingService;
        this.advertisementService = advertisementService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, HttpServletRequest request) {
        var categories = categoryService.getActiveCategories();
        List<Technician> featured = discoveryService.searchVerifiedTechnicians(null, null, null, "rating");

        Map<Long, Double> ratings = new LinkedHashMap<>();
        Map<Long, Long> completedJobs = new LinkedHashMap<>();
        for (Technician t : featured) {
            ratings.put(t.getId(), discoveryService.getAverageRating(t.getId()));
            completedJobs.put(t.getId(), discoveryService.getCompletedJobsCount(t.getId()));
        }

        List<Review> recentReviews = reviewRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> r.getModerationStatus() == ModerationStatus.VISIBLE)
                .limit(6)
                .toList();

        var activeAds = advertisementService.getActiveApprovedAds(AdPlacement.HOME_SIDEBAR);
        if (!activeAds.isEmpty()) {
            advertisementService.recordImpressions(activeAds, request.getRemoteAddr());
        }
        model.addAttribute("categories", categories);
        model.addAttribute("featuredListings", featuredListingService.getActiveFeaturedListings());
        model.addAttribute("homeAds", activeAds);
        model.addAttribute("technicians", featured);
        model.addAttribute("ratings", ratings);
        model.addAttribute("completedJobs", completedJobs);
        model.addAttribute("recentReviews", recentReviews);

        // Live Database Statistics (never hardcoded)
        model.addAttribute("statCustomers", customerRepository.count());
        model.addAttribute("statVerifiedTechs", technicianRepository
                .countByVerificationStatusAndAvailableTrueAndUserAccountStatus(
                        VerificationStatus.VERIFIED, com.ebdp.repair.entity.enums.AccountStatus.ACTIVE));
        model.addAttribute("statCompletedRepairs", requestRepository.countByStatus(RepairStatus.COMPLETED));
        model.addAttribute("statCategories", categories.size());
        return "public/home";
    }

    @GetMapping("/ads/click/{id}")
    public String trackAdClick(@PathVariable Long id, HttpServletRequest request) {
        String safeDestination = advertisementService.recordClickAndGetSafeRedirectUrl(id, request.getRemoteAddr());
        return "redirect:" + safeDestination;
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("statVerifiedTechs", technicianRepository.countByVerificationStatus(VerificationStatus.VERIFIED));
        model.addAttribute("statCompletedRepairs", requestRepository.countByStatus(RepairStatus.COMPLETED));
        return "public/about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "public/contact";
    }

    @PostMapping("/contact")
    public String submitContact(@RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String message,
                                RedirectAttributes redirectAttributes) {
        if (name.isBlank() || email.isBlank() || message.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all contact form fields.");
            return "redirect:/contact";
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Thank you, " + name.trim() + "! Your message has been received by the EBDP Debre Berhan support team.");
        return "redirect:/contact";
    }

    @GetMapping("/technicians")
    public String searchTechnicians(@RequestParam(required = false) Long categoryId,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Double minRating,
                                    @RequestParam(required = false, defaultValue = "name") String sort,
                                    Model model) {
        List<Technician> technicians = discoveryService.searchVerifiedTechnicians(categoryId, keyword, minRating, sort);
        Map<Long, Double> ratings = new LinkedHashMap<>();
        Map<Long, Long> completedJobs = new LinkedHashMap<>();
        for (Technician t : technicians) {
            ratings.put(t.getId(), discoveryService.getAverageRating(t.getId()));
            completedJobs.put(t.getId(), discoveryService.getCompletedJobsCount(t.getId()));
        }
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("technicians", technicians);
        model.addAttribute("ratings", ratings);
        model.addAttribute("completedJobs", completedJobs);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minRating", minRating);
        model.addAttribute("sort", sort);
        return "public/technicians";
    }

    @GetMapping("/technicians/{id}")
    public String technicianProfile(@PathVariable Long id, Model model) {
        Technician tech = discoveryService.getVerifiedTechnicianOrThrow(id);
        model.addAttribute("technician", tech);
        model.addAttribute("reviews", discoveryService.getVisibleReviews(id));
        model.addAttribute("averageRating", discoveryService.getAverageRating(id));
        model.addAttribute("completedJobsCount", discoveryService.getCompletedJobsCount(id));
        return "public/technician-profile";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "public/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerDto", new RegisterRequestDto());
        model.addAttribute("categories", categoryService.getActiveCategories());
        return "public/register";
    }

    @PostMapping("/register")
    public String registerSubmit(@Valid @ModelAttribute("registerDto") RegisterRequestDto registerDto,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getActiveCategories());
            return "public/register";
        }
        try {
            userService.registerPublicUser(registerDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Please sign in.");
            return "redirect:/login";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.getActiveCategories());
            return "public/register";
        }
    }

    @GetMapping("/dashboard")
    public String roleDashboardRedirect(@AuthenticationPrincipal CustomUserDetails user) {
        if (user == null) {
            return "redirect:/login";
        }
        RoleName role = user.getRoleName();
        return switch (role) {
            case CUSTOMER -> "redirect:/customer/dashboard";
            case TECHNICIAN -> "redirect:/technician/dashboard";
            case ADMIN -> "redirect:/admin/dashboard";
            case OWNER -> "redirect:/";
            case PLATFORM_OWNER -> "redirect:/owner/dashboard";
        };
    }

    /**
     * Public homepage data for a future standalone frontend.
     * Keeps the existing Thymeleaf homepage unchanged.
     */
    @GetMapping("/api/public/home")
    @ResponseBody
    public Map<String, Object> apiHome() {
        var categories = categoryService.getActiveCategories();
        List<Technician> featured = discoveryService.searchVerifiedTechnicians(null, null, null, "rating")
                .stream().limit(6).toList();

        List<Map<String, Object>> technicianItems = featured.stream()
                .map(t -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", t.getId());
                    item.put("fullName", t.getUser().getFullName());
                    item.put("workshopName", t.getWorkshopName() != null ? t.getWorkshopName() : "");
                    item.put("serviceArea", t.getServiceArea() != null ? t.getServiceArea() : "");
                    item.put("experienceYears", t.getExperienceYears());
                    item.put("rating", discoveryService.getAverageRating(t.getId()));
                    item.put("completedJobs", discoveryService.getCompletedJobsCount(t.getId()));
                    return item;
                })
                .toList();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("customers", customerRepository.count());
        stats.put("verifiedTechnicians", technicianRepository
                .countByVerificationStatusAndAvailableTrueAndUserAccountStatus(
                        VerificationStatus.VERIFIED, com.ebdp.repair.entity.enums.AccountStatus.ACTIVE));
        stats.put("completedRepairs", requestRepository.countByStatus(RepairStatus.COMPLETED));
        stats.put("categories", categories.size());

        Map<Long, Long> sidebarCategoryCounts = new LinkedHashMap<>();
        technicianRepository.countPublicTechniciansByCategory(
                VerificationStatus.VERIFIED, com.ebdp.repair.entity.enums.AccountStatus.ACTIVE)
                .forEach(row -> sidebarCategoryCounts.put((Long) row[0], (Long) row[1]));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("stats", stats);
        response.put("sidebarCategoryCounts", sidebarCategoryCounts);
        response.put("technicians", technicianItems);
        response.put("recentReviews", reviewRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(review -> review.getModerationStatus() == ModerationStatus.VISIBLE)
                .limit(6)
                .map(review -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", review.getId());
                    item.put("rating", review.getRating());
                    item.put("comment", review.getComment());
                    item.put("customerName", review.getCustomer().getUser().getFullName());
                    item.put("technicianName", review.getTechnician().getUser().getFullName());
                    return item;
                })
                .toList());
        response.put("featuredListings", featuredListingService.getActiveFeaturedListings().stream()
                .map(listing -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    Technician tech = listing.getTechnician();
                    item.put("id", listing.getId());
                    item.put("technicianId", tech.getId());
                    item.put("technicianName", tech.getUser().getFullName());
                    item.put("workshopName", tech.getWorkshopName() != null ? tech.getWorkshopName() : "");
                    item.put("campaignTitle", listing.getCampaignTitle());
                    return item;
                })
                .toList());
        response.put("homeAds", advertisementService.getActiveApprovedAds(AdPlacement.HOME_SIDEBAR).stream()
                .map(ad -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", ad.getId());
                    item.put("advertiserName", ad.getAdvertiserName());
                    item.put("title", ad.getTitle());
                    item.put("imageUrl", ad.getImageUrl());
                    // Keep the destination private; clicks must pass through backend validation/tracking.
                    item.put("clickUrl", "/ads/click/" + ad.getId());
                    return item;
                })
                .toList());
        response.put("categories", categories.stream()
                .map(category -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", category.getId());
                    item.put("name", category.getCategoryName());
                    item.put("description", category.getDescription());
                    item.put("iconClass", category.getIconClass());
                    item.put("imageUrl", category.getImageUrl());
                    return item;
                })
                .toList());
        return response;
    }

    @GetMapping("/api/public/technicians")
    @ResponseBody
    public List<Map<String, Object>> apiSearchTechnicians(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false, defaultValue = "name") String sort) {
        return discoveryService.searchVerifiedTechnicians(categoryId, keyword, minRating, sort).stream()
                .map(t -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", t.getId());
                    item.put("fullName", t.getUser().getFullName());
                    item.put("workshopName", t.getWorkshopName() != null ? t.getWorkshopName() : "");
                    item.put("workshopAddress", t.getWorkshopAddress() != null ? t.getWorkshopAddress() : "");
                    item.put("serviceArea", t.getServiceArea() != null ? t.getServiceArea() : "");
                    item.put("availability", t.getAvailability() != null ? t.getAvailability() : "");
                    item.put("experienceYears", t.getExperienceYears());
                    item.put("rating", discoveryService.getAverageRating(t.getId()));
                    item.put("completedJobs", discoveryService.getCompletedJobsCount(t.getId()));
                    item.put("specialties", t.getSpecialties().stream()
                            .map(s -> s.getCategory().getCategoryName())
                            .toList());
                    return item;
                })
                .toList();
    }

    @GetMapping("/api/public/technicians/{id}")
    @ResponseBody
    public Map<String, Object> apiTechnicianProfile(@PathVariable Long id) {
        Technician technician = discoveryService.getVerifiedTechnicianOrThrow(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", technician.getId());
        response.put("fullName", technician.getUser().getFullName());
        response.put("profilePhotoPath", technician.getUser().getProfilePhotoPath());
        response.put("bio", technician.getBio());
        response.put("workshopName", technician.getWorkshopName());
        response.put("workshopAddress", technician.getWorkshopAddress());
        response.put("serviceArea", technician.getServiceArea());
        response.put("availability", technician.getAvailability());
        response.put("experienceYears", technician.getExperienceYears());
        response.put("rating", discoveryService.getAverageRating(technician.getId()));
        response.put("completedJobs", discoveryService.getCompletedJobsCount(technician.getId()));
        response.put("specialties", technician.getSpecialties().stream()
                .map(specialty -> specialty.getCategory().getCategoryName())
                .toList());
        response.put("reviews", discoveryService.getVisibleReviews(technician.getId()).stream()
                .map(review -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", review.getId());
                    item.put("rating", review.getRating());
                    item.put("comment", review.getComment());
                    item.put("customerName", review.getCustomer().getUser().getFullName());
                    item.put("createdAt", review.getCreatedAt().toLocalDate().toString());
                    return item;
                })
                .toList());
        return response;
    }

    @GetMapping("/api/public/categories")
    @ResponseBody
    public List<Map<String, Object>> apiCategories() {
        return categoryService.getActiveCategories().stream()
                .map(c -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", c.getId());
                    item.put("name", c.getCategoryName());
                    item.put("description", c.getDescription());
                    item.put("iconClass", c.getIconClass());
                    item.put("imageUrl", c.getImageUrl());
                    return item;
                })
                .toList();
    }
}
