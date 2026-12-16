package com.ebdp.repair;

import com.ebdp.repair.dto.*;
import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.UnauthorizedAccessException;
import com.ebdp.repair.repository.*;
import com.ebdp.repair.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end integration, security, and business-rule test suite covering all
 * 18 mandatory scenarios across Customer, Technician, and Administrator workflows.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EbdpFullAuditEndToEndTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserService userService;
    @Autowired private AdminService adminService;
    @Autowired private RepairCategoryService categoryService;
    @Autowired private TechnicianDiscoveryService discoveryService;
    @Autowired private RepairRequestService requestService;
    @Autowired private NotificationService notificationService;
    @Autowired private VerificationDocumentService documentService;
    @Autowired private UserRepository userRepository;
    @Autowired private TechnicianRepository technicianRepository;
    @Autowired private RepairCategoryRepository categoryRepository;
    @Autowired private RepairRequestRepository requestRepository;
    @Autowired private CostEstimateRepository estimateRepository;
    @Autowired private ReviewRepository reviewRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private com.ebdp.repair.security.CustomUserDetails detailsFor(String email) {
        User u = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        return new com.ebdp.repair.security.CustomUserDetails(u);
    }

    private byte[] tinyPngBytes() throws Exception {
        BufferedImage img = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    @Test
    void test1_customerRegistrationDuplicateChecksLoginAndPasswordChange() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("accountType", "CUSTOMER")
                        .param("fullName", "Birtukan Alemu")
                        .param("email", "birtukan@ebdp.et")
                        .param("phone", "+251911887766")
                        .param("password", "pass1234")
                        .param("address", "Kebele 06, Debre Berhan"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User created = userRepository.findByEmailIgnoreCase("birtukan@ebdp.et").orElseThrow();
        assertEquals(RoleName.CUSTOMER, created.getRole().getRoleName());
        assertTrue(passwordEncoder.matches("pass1234", created.getPasswordHash()));

        // Duplicate email rejected
        RegisterRequestDto dupEmail = new RegisterRequestDto();
        dupEmail.setAccountType("CUSTOMER");
        dupEmail.setFullName("Other User");
        dupEmail.setEmail("birtukan@ebdp.et");
        dupEmail.setPhone("+251911000999");
        dupEmail.setPassword("pass1234");
        assertThrows(BusinessRuleException.class, () -> userService.registerPublicUser(dupEmail));

        // Duplicate phone rejected
        RegisterRequestDto dupPhone = new RegisterRequestDto();
        dupPhone.setAccountType("CUSTOMER");
        dupPhone.setFullName("Other Phone");
        dupPhone.setEmail("otherphone@ebdp.et");
        dupPhone.setPhone("+251911887766");
        dupPhone.setPassword("pass1234");
        assertThrows(BusinessRuleException.class, () -> userService.registerPublicUser(dupPhone));

        // Login succeeds and password change works
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "birtukan@ebdp.et")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        userService.changePassword(created.getId(), "pass1234", "newPass999", "newPass999");
        assertTrue(passwordEncoder.matches("newPass999",
                userRepository.findById(created.getId()).orElseThrow().getPasswordHash()));
    }

    @Test
    void test2_to_test6_technicianRegistrationApprovalDocumentAndPublicSearch() throws Exception {
        RepairCategory plumbingCat = categoryRepository.findByCategoryNameIgnoreCase("Plumbing Repair").orElseThrow();

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("accountType", "TECHNICIAN")
                        .param("fullName", "Yohannes Girma")
                        .param("email", "yohannes@ebdp.et")
                        .param("phone", "+251922334466")
                        .param("password", "techpass1")
                        .param("workshopName", "Yohannes Plumbing & Pipe Works")
                        .param("workshopAddress", "Kebele 07, Debre Berhan")
                        .param("serviceArea", "Kebele 07 & Tebase")
                        .param("categoryIds", String.valueOf(plumbingCat.getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        Technician tech = technicianRepository.findByUserEmailIgnoreCase("yohannes@ebdp.et").orElseThrow();
        assertEquals(VerificationStatus.PENDING, tech.getVerificationStatus());
        assertEquals(1, tech.getSpecialties().size());

        // Pending technician is NOT in public search
        assertFalse(discoveryService.searchVerifiedTechnicians(null, "Yohannes").stream()
                .anyMatch(t -> t.getId().equals(tech.getId())));

        // Technician uploads verification document
        MockMultipartFile docFile = new MockMultipartFile(
                "document", "license.png", "image/png", tinyPngBytes());
        mockMvc.perform(multipart("/technician/profile/document")
                        .file(docFile)
                        .with(csrf())
                        .with(user(detailsFor("yohannes@ebdp.et"))))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/technician/profile"));
        assertNotNull(technicianRepository.findById(tech.getId()).orElseThrow().getVerificationDocumentPath());

        // Admin views technician details & document and approves technician
        mockMvc.perform(get("/admin/technicians/" + tech.getId())
                        .with(user(detailsFor("admin@ebdp.et"))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yohannes Girma")));

        mockMvc.perform(get("/admin/technicians/" + tech.getId() + "/document")
                        .with(user(detailsFor("admin@ebdp.et"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/admin/technicians/" + tech.getId() + "/verify")
                        .with(csrf())
                        .with(user(detailsFor("admin@ebdp.et")))
                        .param("status", "VERIFIED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/technicians"));

        // Approved technician now appears in public search and category-keyword search
        assertTrue(discoveryService.searchVerifiedTechnicians(plumbingCat.getId(), null).stream()
                .anyMatch(t -> t.getId().equals(tech.getId())));
        assertTrue(discoveryService.searchVerifiedTechnicians(null, "Plumbing").stream()
                .anyMatch(t -> t.getId().equals(tech.getId())));

        mockMvc.perform(get("/api/public/technicians").param("keyword", "Plumbing"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yohannes Girma")));
    }

    @Test
    void test7_to_test13_completeBookingEstimateRevisionExecutionAndReviewLifecycle() throws Exception {
        User customer = userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow();
        User tech1User = userRepository.findByEmailIgnoreCase("tech1@ebdp.et").orElseThrow();
        Technician tech1 = userService.getTechnicianByUserId(tech1User.getId());
        RepairCategory cat = categoryRepository.findByCategoryNameIgnoreCase("Computer and Laptop Repair").orElseThrow();

        // TEST 7: Customer creates a booking with a supporting image and modifies while PENDING
        MockMultipartFile problemImg = new MockMultipartFile(
                "problemImage", "broken.png", "image/png", tinyPngBytes());
        mockMvc.perform(multipart("/customer/requests/new")
                        .file(problemImg)
                        .with(csrf())
                        .with(user(detailsFor("customer@ebdp.et")))
                        .param("categoryId", String.valueOf(cat.getId()))
                        .param("technicianId", String.valueOf(tech1.getId()))
                        .param("serviceMode", "HOME_SERVICE")
                        .param("serviceLocation", "Kebele 05, Near Dashen Bank")
                        .param("preferredDatetime", "2027-01-15T10:30")
                        .param("description", "Laptop fan makes loud grinding noise and shuts down."))
                .andExpect(status().is3xxRedirection());

        RepairRequest req = requestRepository.findByCustomerIdOrderByCreatedAtDesc(
                userService.getCustomerByUserId(customer.getId()).getId()).get(0);
        assertNotNull(req.getProblemImagePath());
        assertEquals(RepairStatus.PENDING, req.getStatus());

        // Customer & Technician can both view the attached problem image
        mockMvc.perform(get("/customer/requests/" + req.getId() + "/image")
                        .with(user(detailsFor("customer@ebdp.et"))))
                .andExpect(status().isOk());
        mockMvc.perform(get("/technician/requests/" + req.getId() + "/image")
                        .with(user(detailsFor("tech1@ebdp.et"))))
                .andExpect(status().isOk());

        // Customer modifies pending request
        RepairRequestCreateDto editDto = new RepairRequestCreateDto();
        editDto.setServiceMode(ServiceMode.HOME_SERVICE);
        editDto.setServiceLocation("Kebele 05, Updated House 22");
        editDto.setDescription("Updated: laptop fan grinding and overheating.");
        editDto.setPreferredDatetime(LocalDateTime.now().plusDays(2));
        requestService.updatePendingRequest(req.getId(), customer.getId(), editDto);
        assertEquals("Kebele 05, Updated House 22",
                requestRepository.findById(req.getId()).orElseThrow().getServiceLocation());

        // TEST 8: Technician receives and accepts booking & updates appointment
        requestService.acceptRequest(req.getId(), tech1User.getId());
        assertEquals(RepairStatus.ACCEPTED, requestRepository.findById(req.getId()).orElseThrow().getStatus());
        List<Appointment> appts = requestService.getAppointmentsForRequest(req.getId());
        assertFalse(appts.isEmpty());
        requestService.updateAppointmentStatus(appts.get(0).getId(), tech1User.getId(), AppointmentStatus.CONFIRMED);

        // TEST 9: Technician submits estimate with travel fee & other charges
        CostEstimateDto est1 = new CostEstimateDto();
        est1.setLaborCost(new BigDecimal("400.00"));
        est1.setPartsCost(new BigDecimal("300.00"));
        est1.setTravelFee(new BigDecimal("50.00"));
        est1.setOtherCharges(new BigDecimal("25.00"));
        est1.setEstimatedCompletionTime("3 hours");
        est1.setDescription("Replace cooling fan and apply thermal paste.");
        CostEstimate savedEst1 = requestService.sendEstimate(req.getId(), tech1User.getId(), est1);
        assertEquals(0, new BigDecimal("775.00").compareTo(savedEst1.getTotalCost()));
        assertEquals(RepairStatus.ESTIMATE_SENT, requestRepository.findById(req.getId()).orElseThrow().getStatus());

        // TEST 10a: Customer requests estimate revision -> returns to ACCEPTED
        requestService.requestEstimateRevision(req.getId(), customer.getId(), "Can we skip other charges?");
        assertEquals(RepairStatus.ACCEPTED, requestRepository.findById(req.getId()).orElseThrow().getStatus());
        assertEquals(EstimateDecision.DECLINED,
                estimateRepository.findById(savedEst1.getId()).orElseThrow().getCustomerDecision());

        // Technician submits revised estimate & customer approves
        CostEstimateDto est2 = new CostEstimateDto();
        est2.setLaborCost(new BigDecimal("400.00"));
        est2.setPartsCost(new BigDecimal("250.00"));
        est2.setTravelFee(new BigDecimal("50.00"));
        est2.setOtherCharges(BigDecimal.ZERO);
        est2.setEstimatedCompletionTime("2 hours");
        est2.setDescription("Cooling fan replacement (revised).");
        requestService.sendEstimate(req.getId(), tech1User.getId(), est2);
        requestService.decideEstimate(req.getId(), customer.getId(), true);
        assertEquals(RepairStatus.CUSTOMER_CONFIRMED, requestRepository.findById(req.getId()).orElseThrow().getStatus());

        // TEST 11: Technician cannot send new estimate after approval; starts & messages customer
        assertThrows(BusinessRuleException.class, () ->
                requestService.sendEstimate(req.getId(), tech1User.getId(), est2));
        requestService.sendMessage(req.getId(), tech1User.getId(), "On my way to Kebele 05.");
        requestService.startRepair(req.getId(), tech1User.getId());
        assertEquals(RepairStatus.IN_PROGRESS, requestRepository.findById(req.getId()).orElseThrow().getStatus());

        // TEST 12: Technician completes repair & appointment
        requestService.completeRepair(req.getId(), tech1User.getId());
        assertEquals(RepairStatus.COMPLETED, requestRepository.findById(req.getId()).orElseThrow().getStatus());
        assertFalse(notificationService.getUserNotifications(customer.getId()).isEmpty());

        // TEST 13: Customer submits review and average rating updates
        ReviewDto rev = new ReviewDto();
        rev.setRating(4);
        rev.setComment("Quick and transparent laptop cooling repair.");
        requestService.submitReview(req.getId(), customer.getId(), rev);
        assertTrue(reviewRepository.existsByRepairRequestId(req.getId()));
        assertEquals(4.5, discoveryService.getAverageRating(tech1.getId())); // (5 + 4) / 2 = 4.5
    }

    @Test
    void test14_adminDashboardCategoryCrudPaymentsAndRequestSupervision() throws Exception {
        // /admin/payments previously threw a 500 template error on payment.method.Telebirr; verify 200 OK now!
        mockMvc.perform(get("/admin/payments").with(user(detailsFor("admin@ebdp.et"))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Telebirr")));

        // /admin/dashboard renders real DB totals, category stats, and tech performance
        Map<String, Object> stats = adminService.getDashboardStats();
        assertTrue((Long) stats.get("totalCustomers") >= 1);
        mockMvc.perform(get("/admin/dashboard").with(user(detailsFor("admin@ebdp.et"))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Repair Category Statistics")))
                .andExpect(content().string(containsString("Technician Performance")));

        // Category create, update, toggle, and delete (only unused)
        RepairCategory createdCat = categoryService.createCategory(
                "Solar & Inverter Repair", "Solar panels and backup inverters", "bi-sun");
        categoryService.updateCategory(createdCat.getId(), "Solar & UPS Repair",
                "Updated description", "bi-sun-fill", "/images/cat-electrical.svg");
        assertEquals("Solar & UPS Repair", categoryService.getById(createdCat.getId()).getCategoryName());
        categoryService.toggleActive(createdCat.getId());
        assertFalse(categoryService.getById(createdCat.getId()).isActive());
        categoryService.deleteCategory(createdCat.getId());
        assertTrue(categoryRepository.findById(createdCat.getId()).isEmpty());

        // Used category cannot be deleted
        RepairCategory usedCat = categoryRepository.findByCategoryNameIgnoreCase("Computer and Laptop Repair").orElseThrow();
        assertThrows(BusinessRuleException.class, () -> categoryService.deleteCategory(usedCat.getId()));

        // Admin can view request detail and cancel a pending request
        RepairRequest pendingReq = requestRepository.findAll().stream()
                .filter(r -> r.getStatus() == RepairStatus.PENDING)
                .findFirst().orElseThrow();
        mockMvc.perform(get("/admin/requests/" + pendingReq.getId())
                        .with(user(detailsFor("admin@ebdp.et"))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/admin/requests/" + pendingReq.getId() + "/cancel")
                        .with(csrf())
                        .with(user(detailsFor("admin@ebdp.et")))
                        .param("reason", "Duplicate booking"))
                .andExpect(status().is3xxRedirection());
        assertEquals(RepairStatus.CANCELLED, requestRepository.findById(pendingReq.getId()).orElseThrow().getStatus());
    }

    @Test
    void test15_to_test17_authorizationInvalidFormsAndSearchFilters() throws Exception {
        // TEST 15: Unauthorized access blocked
        mockMvc.perform(get("/admin/dashboard").with(user(detailsFor("customer@ebdp.et"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/technician/dashboard").with(user(detailsFor("customer@ebdp.et"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/customer/dashboard").with(user(detailsFor("tech1@ebdp.et"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/technicians/1/document").with(user(detailsFor("customer@ebdp.et"))))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/technician/documents/self"))
                .andExpect(status().is3xxRedirection()); // redirects to /login

        // Admin cannot suspend self
        User admin = userRepository.findByEmailIgnoreCase("admin@ebdp.et").orElseThrow();
        assertThrows(BusinessRuleException.class, () -> userService.toggleAccountStatus(admin.getId(), admin.getId()));

        // TEST 16: Invalid forms & payloads rejected cleanly
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("accountType", "ADMIN")
                        .param("fullName", "Bad Actor")
                        .param("email", "badactor@ebdp.et")
                        .param("phone", "+251900112233")
                        .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Customer or Technician")));

        // Invalid document upload (plain text instead of PNG/JPEG/PDF) rejected
        MockMultipartFile badDoc = new MockMultipartFile(
                "document", "bad.txt", "text/plain", "not an image".getBytes());
        User tech1User = userRepository.findByEmailIgnoreCase("tech1@ebdp.et").orElseThrow();
        assertThrows(BusinessRuleException.class, () ->
                documentService.uploadVerificationDocument(tech1User.getId(), badDoc));

        // TEST 17: Search & filters return accurate subsets
        assertFalse(adminService.searchTechnicians("Abebe", VerificationStatus.VERIFIED).isEmpty());
        assertTrue(adminService.searchTechnicians("Abebe", VerificationStatus.REJECTED).isEmpty());
        assertFalse(userService.searchUsers("Selamawit", RoleName.CUSTOMER, AccountStatus.ACTIVE).isEmpty());
        assertFalse(categoryService.searchCategories("Laptop").isEmpty());
    }

    @Test
    void allRolePagesAndPublicEndpointsRenderWithoutTemplateErrors() throws Exception {
        Long verifiedTechId = technicianRepository.findAll().stream()
                .filter(Technician::isEligibleForPublicBooking)
                .findFirst().orElseThrow().getId();
        // Public routes
        for (String url : List.of("/", "/home", "/about", "/contact", "/technicians",
                "/technicians/" + verifiedTechId, "/login", "/register", "/forgot-password",
                "/api/public/categories", "/api/public/technicians", "/actuator/health")) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }

        // Customer routes
        var customerAuth = user(detailsFor("customer@ebdp.et"));
        Long customerReqId = requestRepository.findByCustomerIdOrderByCreatedAtDesc(
                userService.getCustomerByUserId(userRepository.findByEmailIgnoreCase("customer@ebdp.et").orElseThrow().getId()).getId()
        ).get(0).getId();
        for (String url : List.of("/customer/dashboard", "/customer/profile", "/customer/requests/new",
                "/customer/requests/" + customerReqId, "/customer/complaints", "/customer/notifications", "/ai-studio")) {
            mockMvc.perform(get(url).with(customerAuth)).andExpect(status().isOk());
        }

        // Technician routes
        var techAuth = user(detailsFor("tech1@ebdp.et"));
        Long techReqId = requestRepository.findByTechnicianIdOrderByCreatedAtDesc(
                userService.getTechnicianByUserId(userRepository.findByEmailIgnoreCase("tech1@ebdp.et").orElseThrow().getId()).getId()
        ).get(0).getId();
        for (String url : List.of("/technician/dashboard", "/technician/profile",
                "/technician/requests/" + techReqId, "/technician/monetization", "/technician/notifications")) {
            mockMvc.perform(get(url).with(techAuth)).andExpect(status().isOk());
        }

        // Admin routes
        var adminAuth = user(detailsFor("admin@ebdp.et"));
        for (String url : List.of("/admin/dashboard", "/admin/profile", "/admin/technicians",
                "/admin/users", "/admin/categories", "/admin/requests", "/admin/complaints",
                "/admin/reviews", "/admin/payments")) {
            mockMvc.perform(get(url).with(adminAuth)).andExpect(status().isOk());
        }

        // Owner routes
        var ownerAuth = user(detailsFor("owner@ebdp.et"));
        for (String url : List.of("/owner/dashboard", "/owner/profile", "/owner/ads")) {
            mockMvc.perform(get(url).with(ownerAuth)).andExpect(status().isOk());
        }
    }
}

