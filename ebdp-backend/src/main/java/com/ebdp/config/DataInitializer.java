package com.ebdp.config;

import com.ebdp.model.*;
import com.ebdp.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           BusinessRepository businessRepository,
                           ServiceItemRepository serviceItemRepository,
                           ReviewRepository reviewRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.businessRepository = businessRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.reviewRepository = reviewRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Seed default users if none exist
        if (userRepository.count() == 0) {
            System.out.println(">>> EBDP: Seeding initial users...");

            User admin = new User("admin", "admin@ebdp.et", passwordEncoder.encode("admin123"), Role.ADMIN);
            User abebe = new User("abebe_owner", "abebe@gmail.com", passwordEncoder.encode("owner123"), Role.OWNER);
            User tigist = new User("tigist_owner", "tigist@gmail.com", passwordEncoder.encode("owner123"), Role.OWNER);
            User kebede = new User("kebede_cust", "kebede@gmail.com", passwordEncoder.encode("cust123"), Role.CUSTOMER);
            User almaz = new User("almaz_cust", "almaz@gmail.com", passwordEncoder.encode("cust123"), Role.CUSTOMER);

            userRepository.saveAll(Arrays.asList(admin, abebe, tigist, kebede, almaz));
        }

        // Seed categories if none exist
        if (categoryRepository.count() == 0) {
            System.out.println(">>> EBDP: Seeding categories for Debre Birhan...");

            Category catShops = new Category("Shops and Retail", "Supermarkets, mini-marts, clothing stores, traditional Habesha textiles, and local retail shops");
            catShops.setImageUrl("/images/categories/shops-retail.jpg");

            Category catRestaurants = new Category("Restaurants and Cafes", "Traditional Ethiopian cuisine, modern cafes, coffee shops, bakeries, and dining places");
            catRestaurants.setImageUrl("/images/categories/restaurants-cafes.jpg");

            Category catHome = new Category("Home Services", "Electrical wiring, plumbing, water tank installation, woodwork, and residential maintenance");
            catHome.setImageUrl("/images/categories/home-services.jpg");

            Category catIt = new Category("IT and Computer Repair", "Computer diagnostics, laptop repair, network setup, software & mobile phone services");
            catIt.setImageUrl("/images/categories/it-computer-repair.jpg");

            Category catEdu = new Category("Education and Training", "Private tutoring, computer training centers, language academies, and exam preparation");
            catEdu.setImageUrl("/images/categories/education-training.svg");

            Category catHotels = new Category("Hotels and Guest Houses", "Comfortable hotels, guest houses, lodges, and hospitality stays in Debre Birhan");
            catHotels.setImageUrl("/images/categories/hotels-guesthouses.jpg");

            Category catPrint = new Category("Printing & Stationery", "Book binding, digital color printing, photocopies, flyers, and business cards");
            catPrint.setImageUrl("/images/categories/printing-stationery.svg");

            Category catAuto = new Category("Auto Repair & Garage", "Engine maintenance, tire replacement, brake service, and car bodywork");
            catAuto.setImageUrl("/images/categories/auto-repair.svg");

            List<Category> categories = Arrays.asList(catShops, catRestaurants, catHome, catIt, catEdu, catHotels, catPrint, catAuto);
            categoryRepository.saveAll(categories);
        } else {
            // Ensure existing categories have fallback/local image paths if missing
            categoryRepository.findAll().forEach(cat -> {
                if (cat.getImageUrl() == null || cat.getImageUrl().isBlank()) {
                    String n = cat.getName().toLowerCase();
                    if (n.contains("shop") || n.contains("retail") || n.contains("tailor")) {
                        cat.setImageUrl("/images/categories/shops-retail.jpg");
                    } else if (n.contains("restaurant") || n.contains("cafe") || n.contains("coffee")) {
                        cat.setImageUrl("/images/categories/restaurants-cafes.jpg");
                    } else if (n.contains("home") || n.contains("electric") || n.contains("plumb") || n.contains("wood")) {
                        cat.setImageUrl("/images/categories/home-services.jpg");
                    } else if (n.contains("it") || n.contains("computer") || n.contains("mobile")) {
                        cat.setImageUrl("/images/categories/it-computer-repair.jpg");
                    } else if (n.contains("education") || n.contains("train") || n.contains("tutor")) {
                        cat.setImageUrl("/images/categories/education-training.svg");
                    } else if (n.contains("hotel") || n.contains("guest")) {
                        cat.setImageUrl("/images/categories/hotels-guesthouses.jpg");
                    } else if (n.contains("print")) {
                        cat.setImageUrl("/images/categories/printing-stationery.svg");
                    } else if (n.contains("auto") || n.contains("garage")) {
                        cat.setImageUrl("/images/categories/auto-repair.svg");
                    }
                    categoryRepository.save(cat);
                }
            });
        }

        // Seed businesses if none exist
        if (businessRepository.count() == 0) {
            System.out.println(">>> EBDP: Seeding businesses and services for Debre Birhan...");

            User abebe = userRepository.findByUsername("abebe_owner").orElse(null);
            User tigist = userRepository.findByUsername("tigist_owner").orElse(null);
            User kebede = userRepository.findByUsername("kebede_cust").orElse(null);
            User almaz = userRepository.findByUsername("almaz_cust").orElse(null);

            Category catIt = categoryRepository.findByName("IT and Computer Repair").orElse(null);
            Category catHome = categoryRepository.findByName("Home Services").orElse(null);
            Category catShops = categoryRepository.findByName("Shops and Retail").orElse(null);
            Category catRestaurants = categoryRepository.findByName("Restaurants and Cafes").orElse(null);
            Category catHotels = categoryRepository.findByName("Hotels and Guest Houses").orElse(null);
            Category catEdu = categoryRepository.findByName("Education and Training").orElse(null);
            Category catPrinting = categoryRepository.findByName("Printing & Stationery").orElse(null);
            Category catAuto = categoryRepository.findByName("Auto Repair & Garage").orElse(null);

            if (abebe != null && tigist != null) {
                // 1. Debre Birhan Tech Solutions (APPROVED)
                Business b1 = new Business(abebe, catIt, "Debre Birhan Tech Solutions",
                        "Expert computer maintenance, laptop repairs, network setup, and software installation in Debre Birhan city.",
                        "+251911223344", "Kebele 02, Near DB University Main Gate");
                b1.setStatus(BusinessStatus.APPROVED);
                b1.setImageUrl("/images/businesses/db-tech-solutions.jpg");
                b1 = businessRepository.save(b1);

                serviceItemRepository.save(new ServiceItem(b1, "Laptop Diagnostic & OS Installation", "Full virus scan, hardware check, Windows/Linux install", "450 ETB"));
                serviceItemRepository.save(new ServiceItem(b1, "Screen & Keyboard Replacement", "High quality OEM replacement parts with warranty", "From 1,200 ETB"));
                serviceItemRepository.save(new ServiceItem(b1, "Network Cable & Router Setup", "Office and home Wi-Fi configuration and cabling", "800 ETB per setup"));

                // 2. Semien Light & Power Works (APPROVED)
                Business b2 = new Business(abebe, catHome, "Semien Light & Power Works",
                        "Licensed electrical & home contractor offering wiring, plumbing, generator maintenance, and circuit breaker installations.",
                        "+251911556677", "Kebele 04, Next to Commercial Bank of Ethiopia");
                b2.setStatus(BusinessStatus.APPROVED);
                b2.setImageUrl("/images/businesses/semien-light-power.jpg");
                b2 = businessRepository.save(b2);

                serviceItemRepository.save(new ServiceItem(b2, "Home Electrical Wiring", "Complete wiring for newly constructed homes or apartments", "Negotiable / per room"));
                serviceItemRepository.save(new ServiceItem(b2, "Short Circuit & Fuse Repair", "Emergency response troubleshooting and circuit breaker fixes", "350 ETB"));

                // 3. Abebe Retail & Habesha Mart (APPROVED)
                Business b3 = new Business(abebe, catShops, "Abebe Retail & Habesha Mart",
                        "One-stop neighborhood retail store offering quality groceries, Ethiopian spices, household essentials, and traditional textiles.",
                        "+251912345678", "Kebele 05, Tewodros Square");
                b3.setStatus(BusinessStatus.APPROVED);
                b3.setImageUrl("/images/businesses/abebe-retail-mart.jpg");
                b3 = businessRepository.save(b3);

                serviceItemRepository.save(new ServiceItem(b3, "Household & Pantry Basket", "Weekly fresh grains, spices, and kitchen staples", "From 650 ETB"));
                serviceItemRepository.save(new ServiceItem(b3, "Traditional Netela & Fabrics", "Authentic handwoven cotton scarves and Habesha textiles", "From 1,100 ETB"));

                // 4. Ena Buna Cafe & Restaurant (APPROVED)
                Business b4 = new Business(tigist, catRestaurants, "Ena Buna Cafe & Restaurant",
                        "Authentic Debre Birhan coffee house and restaurant serving traditional Ethiopian dishes, fresh pastries, and organic jebena buna.",
                        "+251922889900", "Kebele 03, Main Boulevard");
                b4.setStatus(BusinessStatus.APPROVED);
                b4.setImageUrl("/images/businesses/ena-coffee-bistro.jpg");
                b4 = businessRepository.save(b4);

                serviceItemRepository.save(new ServiceItem(b4, "Traditional Jebena Coffee Ceremony", "Freshly roasted highland Arabica served in traditional style", "120 ETB"));
                serviceItemRepository.save(new ServiceItem(b4, "Special Beyaynetu & Tibs Platter", "Fresh daily lunch and dinner specials", "280 ETB"));

                // 5. Debre Birhan Highland Lodge & Hotel (APPROVED)
                Business b5Hotel = new Business(tigist, catHotels, "Debre Birhan Highland Lodge",
                        "Peaceful boutique guest house and hotel featuring warm highland hospitality, free Wi-Fi, and scenic valley views.",
                        "+251933778899", "Kebele 01, Highland View Road");
                b5Hotel.setStatus(BusinessStatus.APPROVED);
                b5Hotel.setImageUrl("/images/businesses/debre-birhan-lodge.jpg");
                b5Hotel = businessRepository.save(b5Hotel);

                serviceItemRepository.save(new ServiceItem(b5Hotel, "Standard Deluxe Room", "Private suite with breakfast, hot shower, and Wi-Fi", "1,800 ETB / night"));
                serviceItemRepository.save(new ServiceItem(b5Hotel, "Conference & Meeting Hall", "Equipped space for seminars and business workshops", "4,500 ETB / day"));

                // 6. Taffese Modern Printing Center (APPROVED)
                Business b3Print = new Business(tigist, catPrinting, "Taffese Modern Printing Center",
                        "High-quality digital color printing, binding, banner printing, and photocopy services for students and businesses.",
                        "+251922334455", "Kebele 03, Near Taffese Hall");
                b3Print.setStatus(BusinessStatus.APPROVED);
                b3Print.setImageUrl("/images/businesses/taffese-printing.svg");
                b3Print = businessRepository.save(b3Print);

                serviceItemRepository.save(new ServiceItem(b3Print, "Thesis & Document Binding", "Spiral and hard-cover book binding for university students", "80 ETB per book"));
                serviceItemRepository.save(new ServiceItem(b3Print, "Color Poster & Banner Printing", "High resolution vinyl and canvas color printouts", "150 ETB / sq meter"));

                // 7. Debre Birhan Academic Tutors (PENDING - for admin approval demonstration)
                Business b5 = new Business(abebe, catEdu, "Debre Birhan Academic Tutors",
                        "Experienced university-level and high school tutors for Natural Science, Maths, English, and IT training.",
                        "+251944556677", "Kebele 01, City Center Mall, 2nd Floor");
                b5.setStatus(BusinessStatus.PENDING);
                b5.setImageUrl("/images/businesses/db-academic-tutors.svg");
                businessRepository.save(b5);

                // 8. Abyssinia Fast Auto Garage (REJECTED - for rejection & resubmission demonstration)
                Business b6 = new Business(tigist, catAuto, "Abyssinia Fast Auto Garage",
                        "Complete vehicle overhaul, wheel alignment, oil changes, and electrical diagnosis.",
                        "+251955667788", "Kebele 09, Addis Ababa Exit Road");
                b6.setStatus(BusinessStatus.REJECTED);
                b6.setRejectionReason("Please provide a valid trade license registration number in your description.");
                b6.setImageUrl("/images/businesses/abyssinia-garage.svg");
                businessRepository.save(b6);

                // Seed Reviews
                if (kebede != null && almaz != null) {
                    reviewRepository.save(new Review(b1, kebede, 5, "Debre Birhan Tech Solutions fixed my laptop in 2 hours before my exam! Excellent work."));
                    reviewRepository.save(new Review(b2, kebede, 4, "Semien Light did clean electrical wiring at my new shop. Very professional."));
                    reviewRepository.save(new Review(b3Print, almaz, 5, "Printed my senior graduation research poster here. The color quality was sharp and fast service!"));
                    reviewRepository.save(new Review(b4, almaz, 5, "Best buna and warm atmosphere in Debre Birhan! Highly recommended."));
                }
            }
            System.out.println(">>> EBDP: Seeding completed successfully.");
        }
    }
}
