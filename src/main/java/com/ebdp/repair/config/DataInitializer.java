package com.ebdp.repair.config;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds initial roles, the 9 Debre Berhan repair categories, and sample accounts
 * if the database is empty so the application is ready for immediate demonstration.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(RoleRepository roleRepo,
                                   UserRepository userRepo,
                                   CustomerRepository customerRepo,
                                   TechnicianRepository techRepo,
                                   RepairCategoryRepository categoryRepo,
                                   TechnicianServiceRepository techServiceRepo,
                                   RepairRequestRepository requestRepo,
                                   RepairStatusHistoryRepository historyRepo,
                                   CostEstimateRepository estimateRepo,
                                   PaymentRepository paymentRepo,
                                   ReviewRepository reviewRepo,
                                   CommissionSettingsRepository commissionSettingsRepo,
                                   SubscriptionPlanRepository subscriptionPlanRepo,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.demo-data.enabled:false}") boolean demoDataEnabled,
                                   @Value("${app.bootstrap-admin.email:}") String bootstrapAdminEmail,
                                   @Value("${app.bootstrap-admin.password:}") String bootstrapAdminPassword,
                                   @Value("${app.bootstrap-admin.name:EBDP Administrator}") String bootstrapAdminName,
                                   @Value("${app.bootstrap-admin.phone:+251116810001}") String bootstrapAdminPhone) {
        return args -> {
            // Safely ensure new roles & monetization defaults exist even on existing DBs
            // Ensure every supported role exists, including legacy business OWNER.
            for (RoleName roleName : RoleName.values()) {
                roleRepo.findByRoleName(roleName)
                        .orElseGet(() -> roleRepo.save(new Role(roleName)));
            }

            Role ownerRole = roleRepo.findByRoleName(RoleName.PLATFORM_OWNER)
                    .orElseThrow(() -> new IllegalStateException("PLATFORM_OWNER role was not initialized"));

            if (commissionSettingsRepo.count() == 0) {
                CommissionSettings settings = new CommissionSettings();
                settings.setCommissionPercent(new BigDecimal("10.00"));
                settings.setIncludeTravelFee(false);
                commissionSettingsRepo.save(settings);
            }

            if (subscriptionPlanRepo.count() == 0) {
                SubscriptionPlan freePlan = new SubscriptionPlan();
                freePlan.setTier(SubscriptionTier.FREE);
                freePlan.setName("Free Plan");
                freePlan.setPrice(BigDecimal.ZERO);
                freePlan.setDurationDays(365);
                freePlan.setBenefits("Essential repair request access, profile listing, estimates, and customer messaging.");
                subscriptionPlanRepo.save(freePlan);

                SubscriptionPlan basicPlan = new SubscriptionPlan();
                basicPlan.setTier(SubscriptionTier.BASIC);
                basicPlan.setName("Basic Pro");
                basicPlan.setPrice(new BigDecimal("250.00"));
                basicPlan.setDurationDays(30);
                basicPlan.setBenefits("All Free features + monthly earnings analytics and priority support.");
                subscriptionPlanRepo.save(basicPlan);

                SubscriptionPlan premiumPlan = new SubscriptionPlan();
                premiumPlan.setTier(SubscriptionTier.PREMIUM);
                premiumPlan.setName("Premium Workshop");
                premiumPlan.setPrice(new BigDecimal("600.00"));
                premiumPlan.setDurationDays(30);
                premiumPlan.setBenefits("All Basic features + discounted featured campaigns and detailed revenue reports.");
                subscriptionPlanRepo.save(premiumPlan);
            }

            // Always seed the 9 core repair categories if missing so production never starts with 0 categories.
            RepairCategory catComputer = ensureCategory(categoryRepo,
                    "Computer and Laptop Repair",
                    "Hardware diagnostics, OS installation, screen and keyboard replacement.",
                    "bi-laptop", "/images/cat-computer.jpg");
            RepairCategory catPhone = ensureCategory(categoryRepo,
                    "Mobile Phone Repair",
                    "Screen repair, battery replacement, charging port and software recovery.",
                    "bi-phone", "/images/cat-phone.jpg");
            RepairCategory catTv = ensureCategory(categoryRepo,
                    "Television and Electronics Repair",
                    "Smart TVs, audio systems, power boards and display troubleshooting.",
                    "bi-tv", "/images/cat-tv.jpg");
            RepairCategory catAppliance = ensureCategory(categoryRepo,
                    "Refrigerator and Washing Machine Repair",
                    "Cooling systems, compressors, motors and household appliance servicing.",
                    "bi-snow", "/images/cat-appliance.jpg");
            RepairCategory catElectrical = ensureCategory(categoryRepo,
                    "Electrical Repair",
                    "Home wiring, circuit breakers, lighting and socket installations.",
                    "bi-lightning-charge", "/images/cat-electrical.jpg");
            RepairCategory catPlumbing = ensureCategory(categoryRepo,
                    "Plumbing Repair",
                    "Pipe leaks, water heaters, bathroom fixtures and drainage repair.",
                    "bi-droplet", "/images/cat-plumbing.jpg");
            RepairCategory catVehicle = ensureCategory(categoryRepo,
                    "Vehicle and Motorcycle Repair",
                    "Engine diagnostics, brake servicing, electrical and mechanical maintenance.",
                    "bi-car-front", "/images/cat-vehicle.jpg");
            ensureCategory(categoryRepo,
                    "Furniture Repair",
                    "Woodwork restoration, hinges, upholstery and structural repairs.",
                    "bi-hammer", "/images/cat-furniture.jpg");
            ensureCategory(categoryRepo,
                    "Other Repair Services",
                    "General technical maintenance and specialized local repair needs.",
                    "bi-wrench-adjustable", "/images/cat-other.jpg");

            // Optional env-configured bootstrap admin for production environments without demo data.
            if (bootstrapAdminEmail != null && !bootstrapAdminEmail.isBlank()
                    && bootstrapAdminPassword != null && bootstrapAdminPassword.length() >= 6
                    && userRepo.findByEmailIgnoreCase(bootstrapAdminEmail.trim()).isEmpty()) {
                Role adminRole = roleRepo.findByRoleName(RoleName.ADMIN).orElseThrow();
                User adminUser = new User();
                adminUser.setRole(adminRole);
                adminUser.setFullName(bootstrapAdminName != null && !bootstrapAdminName.isBlank()
                        ? bootstrapAdminName.trim() : "EBDP Administrator");
                adminUser.setEmail(bootstrapAdminEmail.trim().toLowerCase());
                adminUser.setPhone(bootstrapAdminPhone != null ? bootstrapAdminPhone.trim() : "+251116810001");
                adminUser.setPasswordHash(passwordEncoder.encode(bootstrapAdminPassword));
                adminUser.setAccountStatus(AccountStatus.ACTIVE);
                adminUser.setEmailVerified(true);
                userRepo.save(adminUser);
            }

            // Demo identities and sample repair records must be explicitly enabled.
            // Production keeps roles, categories, and monetization defaults without creating shared passwords.
            if (!demoDataEnabled) {
                return;
            }

            if (userRepo.findByEmailIgnoreCase("owner@ebdp.et").isEmpty()) {
                User ownerUser = new User();
                ownerUser.setRole(ownerRole);
                ownerUser.setFullName("EBDP Platform Owner");
                ownerUser.setEmail("owner@ebdp.et");
                ownerUser.setPhone("+251 11 681 0000");
                ownerUser.setPasswordHash(passwordEncoder.encode("owner123"));
                ownerUser.setAccountStatus(AccountStatus.ACTIVE);
                ownerUser.setEmailVerified(true);
                userRepo.save(ownerUser);
            }

            if (userRepo.findByEmailIgnoreCase("admin@ebdp.et").isPresent()) {
                return;
            }

            Role adminRole = roleRepo.findByRoleName(RoleName.ADMIN).orElseThrow();
            Role customerRole = roleRepo.findByRoleName(RoleName.CUSTOMER).orElseThrow();
            Role techRole = roleRepo.findByRoleName(RoleName.TECHNICIAN).orElseThrow();

            // Admin Account
            User adminUser = new User();
            adminUser.setRole(adminRole);
            adminUser.setFullName("EBDP System Administrator");
            adminUser.setEmail("admin@ebdp.et");
            adminUser.setPhone("+251 11 681 0001");
            adminUser.setPasswordHash(passwordEncoder.encode("admin123"));
            adminUser.setAccountStatus(AccountStatus.ACTIVE);
            adminUser.setEmailVerified(true);
            userRepo.save(adminUser);

            // Verified Technician 1
            User techUser1 = new User();
            techUser1.setRole(techRole);
            techUser1.setFullName("Abebe Kebede");
            techUser1.setEmail("tech1@ebdp.et");
            techUser1.setPhone("+251 91 122 3344");
            techUser1.setPasswordHash(passwordEncoder.encode("tech123"));
            techUser1.setAccountStatus(AccountStatus.ACTIVE);
            techUser1.setEmailVerified(true);
            userRepo.save(techUser1);

            Technician tech1 = new Technician();
            tech1.setUser(techUser1);
            tech1.setVerificationStatus(VerificationStatus.VERIFIED);
            tech1.setWorkshopName("Shewa Tech & Laptop Clinic");
            tech1.setWorkshopAddress("Kebele 04, Near Debre Berhan University Main Road");
            tech1.setServiceArea("Debre Berhan Central, Tebase, Kebele 04-07");
            tech1.setAvailability("Mon - Sat, 8:30 AM - 6:00 PM");
            tech1.setExperienceYears(7);
            tech1.setAvailable(true);
            tech1.setBio("Certified IT & electronics technician with 7 years of experience in laptop motherboard, screen, and smartphone repairs.");
            techRepo.save(tech1);

            for (RepairCategory cat : List.of(catComputer, catPhone, catTv)) {
                TechnicianService ts = new TechnicianService();
                ts.setTechnician(tech1);
                ts.setCategory(cat);
                ts.setExperienceDetails("7+ years workshop & home service");
                techServiceRepo.save(ts);
            }

            // Verified Technician 2
            User techUser2 = new User();
            techUser2.setRole(techRole);
            techUser2.setFullName("Mekdes Tadesse");
            techUser2.setEmail("tech2@ebdp.et");
            techUser2.setPhone("+251 91 344 5566");
            techUser2.setPasswordHash(passwordEncoder.encode("tech123"));
            techUser2.setAccountStatus(AccountStatus.ACTIVE);
            techUser2.setEmailVerified(true);
            userRepo.save(techUser2);

            Technician tech2 = new Technician();
            tech2.setUser(techUser2);
            tech2.setVerificationStatus(VerificationStatus.VERIFIED);
            tech2.setWorkshopName("Berhan Home & Electrical Solutions");
            tech2.setWorkshopAddress("Kebele 02, Atse Zerea Yacob Square");
            tech2.setServiceArea("All Debre Berhan Kebeles");
            tech2.setAvailability("Mon - Sun, 8:00 AM - 5:30 PM");
            tech2.setExperienceYears(5);
            tech2.setAvailable(true);
            tech2.setBio("Specialist in home electrical systems, refrigerators, washing machines, and plumbing maintenance.");
            techRepo.save(tech2);

            for (RepairCategory cat : List.of(catAppliance, catElectrical, catPlumbing)) {
                TechnicianService ts = new TechnicianService();
                ts.setTechnician(tech2);
                ts.setCategory(cat);
                ts.setExperienceDetails("5+ years residential & commercial service");
                techServiceRepo.save(ts);
            }

            // Pending Technician (should NOT appear in public search until verified by Admin)
            User pendingTechUser = new User();
            pendingTechUser.setRole(techRole);
            pendingTechUser.setFullName("Dawit Tesfaye");
            pendingTechUser.setEmail("pending@ebdp.et");
            pendingTechUser.setPhone("+251 91 777 8899");
            pendingTechUser.setPasswordHash(passwordEncoder.encode("tech123"));
            pendingTechUser.setAccountStatus(AccountStatus.ACTIVE);
            userRepo.save(pendingTechUser);

            Technician pendingTech = new Technician();
            pendingTech.setUser(pendingTechUser);
            pendingTech.setVerificationStatus(VerificationStatus.PENDING);
            pendingTech.setWorkshopName("Dawit Auto & Furniture Works");
            pendingTech.setWorkshopAddress("Kebele 08, Industrial Zone");
            pendingTech.setServiceArea("Debre Berhan");
            pendingTech.setAvailability("Mon - Fri, 9:00 AM - 5:00 PM");
            pendingTech.setBio("Vehicle and furniture technician awaiting admin verification.");
            techRepo.save(pendingTech);

            TechnicianService pendingTs = new TechnicianService();
            pendingTs.setTechnician(pendingTech);
            pendingTs.setCategory(catVehicle);
            techServiceRepo.save(pendingTs);

            // Customer Account
            User customerUser = new User();
            customerUser.setRole(customerRole);
            customerUser.setFullName("Selamawit Bekele");
            customerUser.setEmail("customer@ebdp.et");
            customerUser.setPhone("+251 92 233 4455");
            customerUser.setPasswordHash(passwordEncoder.encode("customer123"));
            customerUser.setAccountStatus(AccountStatus.ACTIVE);
            customerUser.setEmailVerified(true);
            userRepo.save(customerUser);

            Customer customer = new Customer();
            customer.setUser(customerUser);
            customer.setAddress("Kebele 05, Debre Berhan");
            customer.setProfileDetails("Prefers afternoon home visits or weekend workshop drop-off.");
            customerRepo.save(customer);

            // Sample Completed Request + Estimate + Payment + Review
            RepairRequest completedReq = new RepairRequest();
            completedReq.setCustomer(customer);
            completedReq.setTechnician(tech1);
            completedReq.setCategory(catComputer);
            completedReq.setServiceMode(ServiceMode.WORKSHOP_SERVICE);
            completedReq.setWorkshopDetails(tech1.getWorkshopName() + " - " + tech1.getWorkshopAddress());
            completedReq.setDescription("Laptop screen flickering and overheating during heavy use. Needs thermal paste and display cable check.");
            completedReq.setPreferredDatetime(LocalDateTime.now().minusDays(4));
            completedReq.setStatus(RepairStatus.COMPLETED);
            requestRepo.save(completedReq);

            historyRepo.save(new RepairStatusHistory(completedReq, null, RepairStatus.PENDING, customerUser, "Submitted"));
            historyRepo.save(new RepairStatusHistory(completedReq, RepairStatus.PENDING, RepairStatus.COMPLETED, techUser1, "Completed successfully"));

            CostEstimate est = new CostEstimate();
            est.setRepairRequest(completedReq);
            est.setTechnician(tech1);
            est.setLaborCost(new BigDecimal("450.00"));
            est.setPartsCost(new BigDecimal("350.00"));
            est.calculateTotal();
            est.setDescription("Thermal paste replacement, fan cleaning, and display flex cable re-seating.");
            est.setCustomerDecision(EstimateDecision.ACCEPTED);
            est.setDecidedAt(LocalDateTime.now().minusDays(3));
            estimateRepo.save(est);

            Payment pay = new Payment();
            pay.setRepairRequest(completedReq);
            pay.setAmount(new BigDecimal("800.00"));
            pay.setPaymentMethod("Telebirr");
            pay.setTransactionReference("TXN-DB-90812");
            pay.setPaymentStatus(PaymentStatus.CONFIRMED);
            paymentRepo.save(pay);

            Review rev = new Review();
            rev.setRepairRequest(completedReq);
            rev.setCustomer(customer);
            rev.setTechnician(tech1);
            rev.setRating(5);
            rev.setComment("Very fast and transparent service. My laptop runs cool and quiet now!");
            rev.setModerationStatus(ModerationStatus.VISIBLE);
            reviewRepo.save(rev);

            // Sample Pending Request
            RepairRequest pendingReq = new RepairRequest();
            pendingReq.setCustomer(customer);
            pendingReq.setTechnician(tech2);
            pendingReq.setCategory(catElectrical);
            pendingReq.setServiceMode(ServiceMode.HOME_SERVICE);
            pendingReq.setServiceLocation("Kebele 05, House No. 114, near St. Gabriel Church");
            pendingReq.setDescription("Kitchen circuit breaker trips whenever the electric stove is turned on.");
            pendingReq.setPreferredDatetime(LocalDateTime.now().plusDays(1));
            pendingReq.setStatus(RepairStatus.PENDING);
            requestRepo.save(pendingReq);
            historyRepo.save(new RepairStatusHistory(pendingReq, null, RepairStatus.PENDING, customerUser, "Submitted"));
        };
    }

    private RepairCategory ensureCategory(RepairCategoryRepository categoryRepo,
                                          String name,
                                          String description,
                                          String iconClass,
                                          String imageUrl) {
        return categoryRepo.findByCategoryNameIgnoreCase(name)
                .map(existing -> {
                    String currentUrl = existing.getImageUrl();
                    if (currentUrl == null || currentUrl.isBlank()
                            || (currentUrl.endsWith(".svg") && !currentUrl.equalsIgnoreCase(imageUrl))) {
                        existing.setImageUrl(imageUrl);
                        return categoryRepo.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> categoryRepo.save(new RepairCategory(name, description, iconClass, imageUrl)));
    }
}
