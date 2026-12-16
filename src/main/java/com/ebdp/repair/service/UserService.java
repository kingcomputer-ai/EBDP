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
        if (userRepository.existsByEmailIgnoreCase(dto.getEmail().trim())) {
            throw new BusinessRuleException("An account with this email already exists.");
        }
        String cleanPhone = dto.getPhone().trim();
        if (userRepository.existsByPhone(cleanPhone)) {
            throw new BusinessRuleException("An account with this phone number already exists.");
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
            Technician savedTech = technicianRepository.save(tech);

            if (dto.getCategoryIds() != null && !dto.getCategoryIds().isEmpty()) {
                for (Long categoryId : dto.getCategoryIds()) {
                    categoryRepository.findById(categoryId).ifPresent(category -> {
                        TechnicianService ts = new TechnicianService();
                        ts.setTechnician(savedTech);
                        ts.setCategory(category);
                        savedTech.getSpecialties().add(ts);
                    });
                }
                technicianRepository.save(savedTech);
            }

            userRepository.findByRoleRoleNameAndAccountStatus(RoleName.ADMIN, AccountStatus.ACTIVE)
                    .forEach(admin -> notificationService.notifyUser(admin,
                            "New Technician Pending Verification",
                            savedUser.getFullName() + " registered as a technician and is awaiting verification."));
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
        String cleanPhone = dto.getPhone().trim();
        ensurePhoneAvailable(cleanPhone, user.getId());
        user.setFullName(dto.getFullName().trim());
        user.setPhone(cleanPhone);
        customer.setAddress(dto.getAddress());
        customer.setProfileDetails(dto.getProfileDetails());
        userRepository.save(user);
        customerRepository.save(customer);
    }

    @Transactional
    public void updateTechnicianProfile(Long userId, TechnicianProfileDto dto) {
        Technician tech = getTechnicianByUserId(userId);
        User user = tech.getUser();
        String cleanPhone = dto.getPhone().trim();
        ensurePhoneAvailable(cleanPhone, user.getId());
        user.setFullName(dto.getFullName().trim());
        user.setPhone(cleanPhone);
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
        String cleanPhone = phone.trim();
        ensurePhoneAvailable(cleanPhone, userId);
        User user = getUserById(userId);
        user.setFullName(fullName.trim());
        user.setPhone(cleanPhone);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword, String confirmPassword) {
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 100) {
            throw new BusinessRuleException("New password must be between 6 and 100 characters.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessRuleException("New password and confirmation do not match.");
        }
        User user = getUserById(userId);
        if (user.getPasswordHash() != null && !user.getPasswordHash().isBlank()) {
            if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
                throw new BusinessRuleException("Current password is incorrect.");
            }
            if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
                throw new BusinessRuleException("New password must be different from your current password.");
            }
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        notificationService.notifyUser(user, "Password Changed", "Your account password was updated successfully.");
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> searchUsers(String keyword, RoleName roleFilter, AccountStatus statusFilter) {
        String q = keyword != null && !keyword.isBlank() ? keyword.trim().toLowerCase() : null;
        return userRepository.findAll().stream()
                .filter(u -> roleFilter == null || u.getRole().getRoleName() == roleFilter)
                .filter(u -> statusFilter == null || u.getAccountStatus() == statusFilter)
                .filter(u -> q == null
                        || u.getFullName().toLowerCase().contains(q)
                        || u.getEmail().toLowerCase().contains(q)
                        || (u.getPhone() != null && u.getPhone().toLowerCase().contains(q)))
                .toList();
    }

    @Transactional
    public void toggleAccountStatus(Long userId) {
        toggleAccountStatus(userId, null);
    }

    @Transactional
    public void toggleAccountStatus(Long userId, Long actorUserId) {
        User user = getUserById(userId);
        if (actorUserId != null && actorUserId.equals(userId)) {
            throw new BusinessRuleException("You cannot suspend your own account.");
        }
        if (user.getRole().getRoleName() == RoleName.ADMIN || user.getRole().getRoleName() == RoleName.PLATFORM_OWNER) {
            throw new BusinessRuleException("Privileged administrator and platform owner accounts cannot be suspended from this action.");
        }
        user.setAccountStatus(user.isActive() ? AccountStatus.SUSPENDED : AccountStatus.ACTIVE);
        userRepository.save(user);
        notificationService.notifyUser(user,
                "Account Status Updated",
                user.isActive() ? "Your account has been reactivated." : "Your account has been suspended by an administrator.");
    }

    @Transactional
    public void changeUserRole(Long actorUserId, Long targetUserId, RoleName newRoleName) {
        if (actorUserId != null && actorUserId.equals(targetUserId)) {
            throw new BusinessRuleException("You cannot change your own role.");
        }
        if (newRoleName == null || newRoleName == RoleName.PLATFORM_OWNER || newRoleName == RoleName.OWNER) {
            throw new BusinessRuleException("Role can only be assigned to CUSTOMER, TECHNICIAN, or ADMIN.");
        }
        User target = getUserById(targetUserId);
        RoleName currentRole = target.getRole().getRoleName();
        if (currentRole == RoleName.PLATFORM_OWNER) {
            throw new BusinessRuleException("Platform owner role cannot be modified.");
        }
        if (currentRole == RoleName.ADMIN && newRoleName != RoleName.ADMIN
                && userRepository.countByRoleRoleNameAndAccountStatus(RoleName.ADMIN, AccountStatus.ACTIVE) <= 1) {
            throw new BusinessRuleException("Cannot remove the last active administrator.");
        }
        Role newRole = roleRepository.findByRoleName(newRoleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + newRoleName));
        target.setRole(newRole);
        userRepository.save(target);

        if (newRoleName == RoleName.CUSTOMER && customerRepository.findByUserId(targetUserId).isEmpty()) {
            Customer customer = new Customer();
            customer.setUser(target);
            customerRepository.save(customer);
        } else if (newRoleName == RoleName.TECHNICIAN && technicianRepository.findByUserId(targetUserId).isEmpty()) {
            Technician tech = new Technician();
            tech.setUser(target);
            tech.setVerificationStatus(VerificationStatus.PENDING);
            tech.setAvailability("Mon - Sat, 8:30 AM - 5:30 PM");
            technicianRepository.save(tech);
        }
    }

    private void ensurePhoneAvailable(String cleanPhone, Long currentUserId) {
        if (cleanPhone == null || cleanPhone.isBlank() || "Not provided".equalsIgnoreCase(cleanPhone)) {
            return;
        }
        userRepository.findByPhone(cleanPhone).ifPresent(existing -> {
            if (currentUserId == null || !existing.getId().equals(currentUserId)) {
                throw new BusinessRuleException("An account with this phone number already exists.");
            }
        });
    }
}
