package com.ebdp.repair;

import com.ebdp.repair.dto.CostEstimateDto;
import com.ebdp.repair.dto.RegisterRequestDto;
import com.ebdp.repair.dto.RepairRequestCreateDto;
import com.ebdp.repair.dto.ReviewDto;
import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.AdPlacement;
import com.ebdp.repair.entity.enums.CampaignStatus;
import com.ebdp.repair.entity.enums.PaymentGatewayType;
import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.entity.enums.ServiceMode;
import com.ebdp.repair.entity.enums.SubscriptionStatus;
import com.ebdp.repair.entity.enums.SubscriptionTier;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.UnauthorizedAccessException;
import com.ebdp.repair.repository.*;
import com.ebdp.repair.security.CustomOAuth2UserService;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies all 10 essential business-rule, workflow, database, and security test cases
 * specified in Section 9 of the EBDP Project Report.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EbdpBusinessRulesAndSecurityTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserService userService;
    @Autowired private RepairRequestService requestService;
    @Autowired private TechnicianDiscoveryService discoveryService;
    @Autowired private AdminService adminService;
    @Autowired private CommissionService commissionService;
    @Autowired private CommissionTransactionRepository commissionTransactionRepository;
    @Autowired private CostEstimateRepository costEstimateRepository;
    @Autowired private SubscriptionService subscriptionService;
    @Autowired private SubscriptionPlanRepository subscriptionPlanRepository;
    @Autowired private TechnicianSubscriptionRepository technicianSubscriptionRepository;
    @Autowired private FeaturedListingService featuredListingService;
    @Autowired private FeaturedListingRepository featuredListingRepository;
    @Autowired private AdvertisementService advertisementService;
    @Autowired private CustomOAuth2UserService customOAuth2UserService;
    @Autowired private TokenSecurityService tokenSecurityService;
    @Autowired private PasswordResetTokenRepository passwordResetTokenRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private UserRepository userRepository;
    @Autowired private TechnicianRepository technicianRepository;
    @Autowired private RepairCategoryRepository categoryRepository;
    @Autowired private RepairRequestRepository requestRepository;

    @Test
    void test1_customerCannotViewOrUpdateAnotherCustomersRequest() {
        User customer1 = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();

        RegisterRequestDto reg2 = new RegisterRequestDto();
        reg2.setFullName("Second Customer");
        reg2.setEmail("customer2@ebdp.et");
        reg2.setPhone("+251911000222");
        reg2.setPassword("secret123");
        reg2.setAccountType("CUSTOMER");
        User customer2 = userService.registerPublicUser(reg2);

        List<RepairRequest> c1Requests = requestService.getCustomerRequests(
                userService.getCustomerByUserId(customer1.getId()).getId());
        Long c1ReqId = c1Requests.get(0).getId();

        assertThrows(UnauthorizedAccessException.class, () ->
                requestService.getAuthorizedRequest(c1ReqId, customer2.getId(), RoleName.CUSTOMER));

        assertThrows(UnauthorizedAccessException.class, () ->
                requestService.cancelRequestByCustomer(c1ReqId, customer2.getId(), "Not mine"));
    }

    @Test
    void test2_technicianCannotViewAnotherTechniciansPrivateRequest() {
        User tech1User = userRepository.findByEmailIgnoreCase("tech1@ebdp.et").orElseThrow();
        User tech2User = userRepository.findByEmailIgnoreCase("tech2@ebdp.et").orElseThrow();

        Technician tech1 = userService.getTechnicianByUserId(tech1User.getId());
        List<RepairRequest> tech1Reqs = requestService.getTechnicianAssignedRequests(tech1.getId());
        Long tech1ReqId = tech1Reqs.get(0).getId();

        assertThrows(UnauthorizedAccessException.class, () ->
                requestService.getAuthorizedRequest(tech1ReqId, tech2User.getId(), RoleName.TECHNICIAN));
    }

    @Test
    void test3_unverifiedOrSuspendedTechnicianIsExcludedFromPublicBooking() {
        User pendingUser = userRepository.findByEmailIgnoreCase("pending@ebdp.et").orElseThrow();
        Technician pendingTech = userService.getTechnicianByUserId(pendingUser.getId());

        List<Technician> publicList = discoveryService.searchVerifiedTechnicians(null, null);
        assertFalse(publicList.stream().anyMatch(t -> t.getId().equals(pendingTech.getId())));

        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        RepairCategory cat = categoryRepository.findAll().get(0);

        RepairRequestCreateDto dto = new RepairRequestCreateDto();
        dto.setCategoryId(cat.getId());
        dto.setTechnicianId(pendingTech.getId());
        dto.setServiceMode(ServiceMode.HOME_SERVICE);
        dto.setServiceLocation("Kebele 05, Debre Berhan");
        dto.setDescription("Need help with repair.");
        dto.setPreferredDatetime(LocalDateTime.now().plusDays(1));

        assertThrows(BusinessRuleException.class, () ->
                requestService.createRequest(customer.getId(), dto));
    }

    @Test
    void test4_homeServiceWithoutLocationIsRejected() {
        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        RepairCategory cat = categoryRepository.findAll().get(0);

        RepairRequestCreateDto dto = new RepairRequestCreateDto();
        dto.setCategoryId(cat.getId());
        dto.setServiceMode(ServiceMode.HOME_SERVICE);
        dto.setServiceLocation("   ");
        dto.setDescription("Laptop screen issue.");
        dto.setPreferredDatetime(LocalDateTime.now().plusDays(1));

        assertThrows(BusinessRuleException.class, () ->
                requestService.createRequest(customer.getId(), dto));
    }

    @Test
    void test5_workshopServiceWithoutSelectedWorkshopIsRejected() {
        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        RepairCategory cat = categoryRepository.findAll().get(0);

        RepairRequestCreateDto dto = new RepairRequestCreateDto();
        dto.setCategoryId(cat.getId());
        dto.setServiceMode(ServiceMode.WORKSHOP_SERVICE);
        dto.setSelectedWorkshopTechnicianId(null);
        dto.setTechnicianId(null);
        dto.setDescription("Phone battery issue.");
        dto.setPreferredDatetime(LocalDateTime.now().plusDays(1));

        assertThrows(BusinessRuleException.class, () ->
                requestService.createRequest(customer.getId(), dto));
    }

    @Test
    void test6_technicianCannotStartWorkBeforeCustomerEstimateConfirmation() {
        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        User tech2User = userRepository.findByEmailIgnoreCase("tech2@ebdp.et").orElseThrow();
        Technician tech2 = userService.getTechnicianByUserId(tech2User.getId());
        RepairCategory cat = categoryRepository.findAll().get(0);

        RepairRequestCreateDto dto = new RepairRequestCreateDto();
        dto.setCategoryId(cat.getId());
        dto.setTechnicianId(tech2.getId());
        dto.setServiceMode(ServiceMode.HOME_SERVICE);
        dto.setServiceLocation("Kebele 02, Debre Berhan");
        dto.setDescription("Kitchen socket sparks when plugged in.");
        dto.setPreferredDatetime(LocalDateTime.now().plusDays(1));

        RepairRequest req = requestService.createRequest(customer.getId(), dto);
        requestService.acceptRequest(req.getId(), tech2User.getId());

        CostEstimateDto estDto = new CostEstimateDto();
        estDto.setLaborCost(new BigDecimal("200.00"));
        estDto.setPartsCost(new BigDecimal("150.00"));
        estDto.setDescription("Socket replacement and wiring check");
        requestService.sendEstimate(req.getId(), tech2User.getId(), estDto);

        // Customer has NOT confirmed yet -> starting repair must fail
        assertThrows(BusinessRuleException.class, () ->
                requestService.startRepair(req.getId(), tech2User.getId()));

        // Now customer confirms -> starting repair succeeds
        requestService.decideEstimate(req.getId(), customer.getId(), true);
        requestService.startRepair(req.getId(), tech2User.getId());
        assertEquals(RepairStatus.IN_PROGRESS, requestRepository.findById(req.getId()).orElseThrow().getStatus());
    }

    @Test
    void test7_invalidStatusTransitionsAreRejected() {
        assertFalse(RepairStatus.PENDING.canTransitionTo(RepairStatus.IN_PROGRESS));
        assertFalse(RepairStatus.PENDING.canTransitionTo(RepairStatus.COMPLETED));
        assertFalse(RepairStatus.COMPLETED.canTransitionTo(RepairStatus.PENDING));
        assertTrue(RepairStatus.PENDING.canTransitionTo(RepairStatus.ACCEPTED));
        assertTrue(RepairStatus.CUSTOMER_CONFIRMED.canTransitionTo(RepairStatus.IN_PROGRESS));
    }

    @Test
    void test8_reviewForNonCompletedRejectedAndDuplicateReviewPrevented() {
        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        Long customerId = userService.getCustomerByUserId(customer.getId()).getId();

        List<RepairRequest> requests = requestService.getCustomerRequests(customerId);
        RepairRequest pendingReq = requests.stream()
                .filter(r -> r.getStatus() == RepairStatus.PENDING)
                .findFirst().orElseThrow();
        RepairRequest completedReq = requests.stream()
                .filter(r -> r.getStatus() == RepairStatus.COMPLETED)
                .findFirst().orElseThrow();

        ReviewDto reviewDto = new ReviewDto();
        reviewDto.setRating(5);
        reviewDto.setComment("Great work");

        // Non-completed repair review rejected
        assertThrows(BusinessRuleException.class, () ->
                requestService.submitReview(pendingReq.getId(), customer.getId(), reviewDto));

        // Seeded completed repair already has 1 review -> duplicate rejected
        assertThrows(BusinessRuleException.class, () ->
                requestService.submitReview(completedReq.getId(), customer.getId(), reviewDto));
    }

    @Test
    void test9_publicUserCannotCreateAdminAccount() {
        RegisterRequestDto dto = new RegisterRequestDto();
        dto.setFullName("Fake Admin");
        dto.setEmail("fakeadmin@ebdp.et");
        dto.setPhone("+251911999888");
        dto.setPassword("password123");
        dto.setAccountType("ADMIN");

        assertThrows(BusinessRuleException.class, () ->
                userService.registerPublicUser(dto));
    }

    @Test
    void test10_dashboardStatisticsReflectActualDatabaseRecords() {
        Map<String, Object> stats = adminService.getDashboardStats();
        assertEquals(userRepository.count(), stats.get("totalUsers"));
        assertEquals(requestRepository.count(), stats.get("totalRequests"));
        assertEquals(technicianRepository.count(), stats.get("totalTechnicians"));
    }

    @Test
    @WithMockUser(username = "customer@ebdp.et", roles = {"CUSTOMER"})
    void securityTest_customerCannotAccessAdminRoutes() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@ebdp.et", roles = {"ADMIN"})
    void securityTest_adminCanAccessAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/css/style.css")))
                .andExpect(content().string(containsString("/css/dashboard.css")))
                .andExpect(content().string(containsString("/css/category-sidebar.css")))
                .andExpect(content().string(containsString("/css/responsive.css")));
    }

    @Test
    void cssFilesAndPublicPagesReturnOkWithProperCssLinks() throws Exception {
        for (String cssPath : List.of("/css/style.css", "/css/auth.css", "/css/dashboard.css",
                "/css/responsive.css", "/css/category-sidebar.css")) {
            mockMvc.perform(get(cssPath)).andExpect(status().isOk());
        }

        for (String page : List.of("/", "/about", "/contact", "/technicians")) {
            mockMvc.perform(get(page))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("/css/style.css")))
                    .andExpect(content().string(containsString("/css/category-sidebar.css")))
                    .andExpect(content().string(containsString("/css/responsive.css")));
        }

        for (String authPage : List.of("/login", "/register")) {
            mockMvc.perform(get(authPage))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("/css/style.css")))
                    .andExpect(content().string(containsString("/css/auth.css")))
                    .andExpect(content().string(containsString("/css/responsive.css")));
        }
    }

    @Test
    void phase3_commissionCalculationExcludesTravelFeeAndPreventsDuplicates() {
        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        User tech2User = userRepository.findByEmailIgnoreCase("tech2@ebdp.et").orElseThrow();
        Technician tech2 = userService.getTechnicianByUserId(tech2User.getId());
        RepairCategory cat = categoryRepository.findAll().get(0);

        RepairRequestCreateDto dto = new RepairRequestCreateDto();
        dto.setCategoryId(cat.getId());
        dto.setTechnicianId(tech2.getId());
        dto.setServiceMode(ServiceMode.HOME_SERVICE);
        dto.setServiceLocation("Kebele 03, Debre Berhan");
        dto.setDescription("Breaker panel inspection and repair.");
        dto.setPreferredDatetime(LocalDateTime.now().plusDays(1));

        RepairRequest req = requestService.createRequest(customer.getId(), dto);
        requestService.acceptRequest(req.getId(), tech2User.getId());

        CostEstimateDto estDto = new CostEstimateDto();
        estDto.setLaborCost(new BigDecimal("600.00"));
        estDto.setPartsCost(new BigDecimal("400.00"));
        estDto.setDescription("Breaker and labor");
        CostEstimate savedEst = requestService.sendEstimate(req.getId(), tech2User.getId(), estDto);
        savedEst.setTravelFee(new BigDecimal("100.00"));
        savedEst.calculateTotal();
        costEstimateRepository.save(savedEst);

        requestService.decideEstimate(req.getId(), customer.getId(), true);
        requestService.startRepair(req.getId(), tech2User.getId());
        requestService.completeRepair(req.getId(), tech2User.getId());

        // 10% of (600 + 400 = 1000) = 100.00; travelFee 100.00 excluded
        CommissionTransaction tx = commissionTransactionRepository.findByRepairRequestId(req.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("1000.00").compareTo(tx.getRepairAmount()));
        assertEquals(0, new BigDecimal("100.00").compareTo(tx.getTravelFeeExcluded()));
        assertEquals(0, new BigDecimal("100.00").compareTo(tx.getCommissionAmount()));
        assertEquals(0, new BigDecimal("900.00").compareTo(tx.getTechnicianAmount()));

        // Calling again must NOT create a duplicate commission record
        long beforeCount = commissionTransactionRepository.count();
        commissionService.recordCommissionForCompletedRepair(req);
        assertEquals(beforeCount, commissionTransactionRepository.count());
    }

    @Test
    @WithMockUser(username = "admin@ebdp.et", roles = {"ADMIN"})
    void phase3_ordinaryAdminCannotAccessPlatformOwnerDashboard() throws Exception {
        mockMvc.perform(get("/owner/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "owner@ebdp.et", roles = {"PLATFORM_OWNER"})
    void phase3_platformOwnerCanAccessOwnerDashboard() throws Exception {
        mockMvc.perform(get("/owner/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Platform Owner Revenue Dashboard")));
    }

    @Test
    void phase4_paidSubscriptionRequiresVerifiedPaymentAndExpiresAutomatically() {
        User tech1User = userRepository.findByEmailIgnoreCase("tech1@ebdp.et").orElseThrow();
        SubscriptionPlan premiumPlan = subscriptionPlanRepository.findByTier(SubscriptionTier.PREMIUM).orElseThrow();

        // Unconfigured Telebirr cannot fake a payment
        TechnicianSubscription telebirrSub = subscriptionService.initiateSubscription(
                tech1User.getId(), premiumPlan.getId(), false, PaymentGatewayType.TELEBIRR);
        assertEquals(SubscriptionStatus.PENDING_PAYMENT, telebirrSub.getStatus());
        assertThrows(BusinessRuleException.class, () ->
                subscriptionService.confirmSubscriptionPayment(telebirrSub.getId(), tech1User.getId(), "FAKE-REF"));

        // Sandbox payment verification activates subscription
        TechnicianSubscription sandboxSub = subscriptionService.initiateSubscription(
                tech1User.getId(), premiumPlan.getId(), true, PaymentGatewayType.SANDBOX);
        TechnicianSubscription active = subscriptionService.confirmSubscriptionPayment(
                sandboxSub.getId(), tech1User.getId(), "TEST-123");
        assertEquals(SubscriptionStatus.ACTIVE, active.getStatus());

        // Simulate expiry in past -> auto-expires
        active.setExpiryDate(LocalDateTime.now().minusDays(1));
        technicianSubscriptionRepository.save(active);
        assertEquals(1, subscriptionService.expireOverdueSubscriptions());
        assertEquals(SubscriptionStatus.EXPIRED,
                technicianSubscriptionRepository.findById(active.getId()).orElseThrow().getStatus());
    }

    @Test
    void phase4_featuredCampaignRequiresVerifiedPaymentAndExpiresAutomatically() {
        User tech1User = userRepository.findByEmailIgnoreCase("tech1@ebdp.et").orElseThrow();

        FeaturedListing campaign = featuredListingService.createCampaign(
                tech1User.getId(), "Top Laptop Clinic", 7, PaymentGatewayType.SANDBOX);
        assertEquals(CampaignStatus.PENDING_PAYMENT, campaign.getStatus());

        FeaturedListing active = featuredListingService.confirmCampaignPayment(
                campaign.getId(), tech1User.getId(), "FEAT-OK");
        assertEquals(CampaignStatus.ACTIVE, active.getStatus());
        assertTrue(featuredListingService.getActiveFeaturedListings().stream()
                .anyMatch(f -> f.getId().equals(active.getId())));

        // Simulate expired campaign
        active.setExpiryDate(LocalDateTime.now().minusHours(2));
        featuredListingRepository.save(active);
        assertEquals(1, featuredListingService.expireOverdueCampaigns());
        assertEquals(CampaignStatus.EXPIRED,
                featuredListingRepository.findById(active.getId()).orElseThrow().getStatus());
    }

    @Test
    void phase5_advertisementRejectsUnsafeUrlsAndTracksImpressionsAndClicks() {
        User owner = userRepository.findByEmailIgnoreCase("owner@ebdp.et").orElseThrow();
        LocalDateTime now = LocalDateTime.now();

        // Reject unsafe javascript: URL
        assertThrows(BusinessRuleException.class, () ->
                advertisementService.createAdvertisement(
                        owner.getId(), "Bad Ad", "XSS", "/images/service-modes.jpg",
                        "javascript:alert(1)", AdPlacement.HOME_SIDEBAR,
                        new BigDecimal("100.00"), now.minusDays(1), now.plusDays(5), true));

        Advertisement ad = advertisementService.createAdvertisement(
                owner.getId(), "Debre Berhan Spare Parts", "Genuine Laptop Chargers",
                "/images/cat-computer.jpg", "https://example.com/chargers",
                AdPlacement.HOME_SIDEBAR, new BigDecimal("300.00"),
                now.minusDays(1), now.plusDays(7), true);

        List<Advertisement> active = advertisementService.getActiveApprovedAds(AdPlacement.HOME_SIDEBAR);
        assertTrue(active.stream().anyMatch(a -> a.getId().equals(ad.getId())));

        advertisementService.recordImpressions(active, "127.0.0.1");
        String redirectUrl = advertisementService.recordClickAndGetSafeRedirectUrl(ad.getId(), "127.0.0.1");
        assertEquals("https://example.com/chargers", redirectUrl);
        assertEquals(1, advertisementService.getImpressionCount(ad.getId()));
        assertEquals(1, advertisementService.getClickCount(ad.getId()));
    }

    @Test
    void phase6_googleOAuthLinksExistingUserAndBlocksPrivilegedRoles() {
        // First-time Google user -> creates CUSTOMER
        CustomUserDetails newDetails = customOAuth2UserService.processOAuthUser("google", Map.of(
                "sub", "google-sub-001",
                "email", "newgoogle@ebdp.et",
                "name", "New Google User",
                "email_verified", true
        ));
        assertTrue(newDetails.isNewlyCreatedOAuthUser());
        assertEquals(RoleName.CUSTOMER, newDetails.getRoleName());

        // Returning Google user -> no duplicate account
        CustomUserDetails returning = customOAuth2UserService.processOAuthUser("google", Map.of(
                "sub", "google-sub-001",
                "email", "newgoogle@ebdp.et",
                "name", "New Google User",
                "email_verified", true
        ));
        assertFalse(returning.isNewlyCreatedOAuthUser());
        assertEquals(newDetails.getUserId(), returning.getUserId());

        // Privileged ADMIN / PLATFORM_OWNER cannot sign in via OAuth
        assertThrows(OAuth2AuthenticationException.class, () ->
                customOAuth2UserService.processOAuthUser("google", Map.of(
                        "sub", "google-sub-admin",
                        "email", "admin@ebdp.et",
                        "name", "Admin",
                        "email_verified", true
                )));
    }

    @Test
    void phase7_passwordResetTokenIsHashedSingleUseAndExpiring() {
        String rawToken = tokenSecurityService.requestPasswordReset("customer@ebdp.et", "127.0.0.1")
                .orElseThrow();

        // Raw token is NOT stored in DB; only SHA-256 hash is stored
        assertTrue(passwordResetTokenRepository.findByTokenHash(rawToken).isEmpty());
        assertTrue(passwordResetTokenRepository.findByTokenHash(tokenSecurityService.sha256(rawToken)).isPresent());

        // Reset password succeeds once
        tokenSecurityService.resetPassword(rawToken, "newSecret123");
        User updated = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        assertTrue(passwordEncoder.matches("newSecret123", updated.getPasswordHash()));

        // Reusing same token fails
        assertThrows(BusinessRuleException.class, () ->
                tokenSecurityService.resetPassword(rawToken, "another123"));

        // Expired token fails
        String secondRaw = tokenSecurityService.requestPasswordReset("customer@ebdp.et", "127.0.0.2")
                .orElseThrow();
        PasswordResetToken secondEntity = passwordResetTokenRepository
                .findByTokenHash(tokenSecurityService.sha256(secondRaw)).orElseThrow();
        secondEntity.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        passwordResetTokenRepository.save(secondEntity);
        assertThrows(BusinessRuleException.class, () ->
                tokenSecurityService.resetPassword(secondRaw, "expiredAttempt123"));
    }

    @Test
    @WithMockUser(username = "owner@ebdp.et", roles = {"PLATFORM_OWNER"})
    void phase9_ownerAdsPageLoadsForPlatformOwner() throws Exception {
        mockMvc.perform(get("/owner/ads"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Advertising Management")));
    }

    @Test
    void command12_restAuthHealthLoginForgotResetAndLogoutWorkEndToEnd() throws Exception {
        // Health endpoint
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        // Generic response for unknown email (no user enumeration)
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@ebdp.et\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("If that email is registered, a password reset link has been sent."));

        // Valid login
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"customer@ebdp.et\",\"password\":\"customer123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.role").value("CUSTOMER"));

        // Wrong password rejected
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"customer@ebdp.et\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized());

        // Invalid reset token rejected
        mockMvc.perform(get("/api/auth/reset-password/validate").param("token", "invalid-token"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.valid").value(false));

        // Logout succeeds
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());
    }

    @Test
    void command12_googleOAuthSavesPictureAndRejectsUnverifiedEmail() {
        assertThrows(OAuth2AuthenticationException.class, () ->
                customOAuth2UserService.processOAuthUser("google", Map.of(
                        "sub", "google-unverified-1",
                        "email", "unverified@ebdp.et",
                        "name", "Unverified User",
                        "email_verified", false
                )));

        CustomUserDetails details = customOAuth2UserService.processOAuthUser("google", Map.of(
                "sub", "google-pic-1",
                "email", "picuser@ebdp.et",
                "name", "Pic User",
                "picture", "https://lh3.googleusercontent.com/a/example",
                "email_verified", true
        ));
        User saved = userRepository.findById(details.getUserId()).orElseThrow();
        assertEquals("https://lh3.googleusercontent.com/a/example", saved.getProfileImageUrl());
        assertEquals(RoleName.CUSTOMER, saved.getRole().getRoleName());
    }
}
