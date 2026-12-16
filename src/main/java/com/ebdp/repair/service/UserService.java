package com.ebdp.repair.service;

import com.ebdp.repair.dto.CustomerProfileDto;
import com.ebdp.repair.dto.RegisterRequestDto;
import com.ebdp.repair.dto.TechnicianProfileDto;
import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Manages user registration, profile updates, and account status.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final RepairCategoryRepository categoryRepository;
    private final TechnicianServiceRepository technicianServiceRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    private final TokenSecurityService tokenSecurityService;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       CustomerRepository customerRepository,
                       TechnicianRepository technicianRepository,
                       RepairCategoryRepository categoryRepository,
                       TechnicianServiceRepository technicianServiceRepository,
                       PasswordEncoder passwordEncoder,
                       NotificationService notificationService,
                       TokenSecurityService tokenSecurityService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
        this.categoryRepository = categoryRepository;
        this.technicianServiceRepository = technicianServiceRepository;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
        this.tokenSecurityService = tokenSecurityService;
    }

    /**
     * Registers a new Customer or Technician.
     * BR-12: Public registration cannot create an ADMIN account.
     */
    @Transactional
    public User registerPublicUser(RegisterRequestDto dto) {
        if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new BusinessRuleException("An account with this email already exists.");
        }

        RoleName requestedRole;
        if ("CUSTOMER".equalsIgnoreCase(dto.getAccountType())) {
            requestedRole = RoleName.CUSTOMER;
        } else if ("TECHNICIAN".equalsIgnoreCase(dto.getAccountType())) {
            requestedRole = RoleName.TECHNICIAN;
        } else {
            throw new BusinessRuleException("Public registration is only allowed for Customer or Technician accounts.");
        }

        Role role = roleRepository.findByRoleName(requestedRole)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + requestedRole));

        User user = new User();
        user.setRole(role);
        user.setFullName(dto.getFullName().trim());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        user.setPhone(dto.getPhone().trim());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setAccountStatus(AccountStatus.ACTIVE);
        User savedUser = userRepository.save(user);

        if (requestedRole == RoleName.CUSTOMER) {
            Customer customer = new Customer();
            customer.setUser(savedUser);
            customer.setAddress(dto.getAddress());
            customerRepository.save(customer);
        } else {
            Technician tech = new Technician();
            tech.setUser(savedUser);
            tech.setVerificationStatus(VerificationStatus.PENDING); // BR-03 / FR-T04: unverified until admin approves
            tech.setWorkshopName(dto.getWorkshopName());
            tech.setWorkshopAddress(dto.getWorkshopAddress());
            tech.setServiceArea(dto.getServiceArea());
            tech.setAvailability("Mon - Sat, 8:30 AM - 5:30 PM");
            technicianRepository.save(tech);
        }

        notificationService.notifyUser(savedUser, "Welcome to EBDP",
                requestedRole == RoleName.TECHNICIAN
                        ? "Your technician account was created and is pending administrator verification."
                        : "Your customer account is active. Please check your email to verify your address.");
        tokenSecurityService.createAndSendVerificationToken(savedUser);

        return savedUser;
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public Customer getCustomerByUserId(Long userId) {
        return customerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
    }

    public Technician getTechnicianByUserId(Long userId) {
        return technicianRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician profile not found"));
    }

    @Transactional
    public void updateCustomerProfile(Long userId, CustomerProfileDto dto) {
        Customer customer = getCustomerByUserId(userId);
        User user = customer.getUser();
        user.setFullName(dto.getFullName().trim());
        user.setPhone(dto.getPhone().trim());
        customer.setAddress(dto.getAddress());
        customer.setProfileDetails(dto.getProfileDetails());
        userRepository.save(user);
        customerRepository.save(customer);
    }

    @Transactional
    public void updateTechnicianProfile(Long userId, TechnicianProfileDto dto) {
        Technician tech = getTechnicianByUserId(userId);
        User user = tech.getUser();
        user.setFullName(dto.getFullName().trim());
        user.setPhone(dto.getPhone().trim());
        tech.setBio(dto.getBio());
        tech.setWorkshopName(dto.getWorkshopName());
        tech.setWorkshopAddress(dto.getWorkshopAddress());
        tech.setServiceArea(dto.getServiceArea());
        tech.setAvailability(dto.getAvailability());
        tech.setExperienceYears(Math.max(0, dto.getExperienceYears()));
        tech.setAvailable(dto.isAvailable());

        userRepository.save(user);
        technicianRepository.save(tech);

        // Update specialties cleanly
        tech.getSpecialties().clear();
        technicianServiceRepository.deleteByTechnicianId(tech.getId());
        if (dto.getCategoryIds() != null) {
            for (Long categoryId : dto.getCategoryIds()) {
                RepairCategory category = categoryRepository.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException("Repair category not found"));
                TechnicianService ts = new TechnicianService();
                ts.setTechnician(tech);
                ts.setCategory(category);
                tech.getSpecialties().add(ts);
            }
        }
        technicianRepository.save(tech);
    }

    @Transactional
    public void updateBasicProfile(Long userId, String fullName, String phone) {
        if (fullName == null || fullName.isBlank() || phone == null || phone.isBlank()) {
            throw new BusinessRuleException("Name and phone are required.");
        }
        User user = getUserById(userId);
        user.setFullName(fullName.trim());
        user.setPhone(phone.trim());
        userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void toggleAccountStatus(Long userId) {
        User user = getUserById(userId);
        if (user.getRole().getRoleName() == RoleName.ADMIN) {
            throw new BusinessRuleException("Administrator accounts cannot be suspended from this action.");
        }
        user.setAccountStatus(user.isActive() ? AccountStatus.SUSPENDED : AccountStatus.ACTIVE);
        userRepository.save(user);
    }
}
