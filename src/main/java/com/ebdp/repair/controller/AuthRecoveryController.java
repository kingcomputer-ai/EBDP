package com.ebdp.repair.controller;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.entity.enums.VerificationStatus;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.*;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.TokenSecurityService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles Forgot Password, Reset Password, Email Verification,
 * and first-time Google OAuth role selection (CUSTOMER or TECHNICIAN only).
 */
@Controller
public class AuthRecoveryController {

    private final TokenSecurityService tokenSecurityService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final RepairRequestRepository repairRequestRepository;

    public AuthRecoveryController(TokenSecurityService tokenSecurityService,
                                  UserRepository userRepository,
                                  RoleRepository roleRepository,
                                  CustomerRepository customerRepository,
                                  TechnicianRepository technicianRepository,
                                  RepairRequestRepository repairRequestRepository) {
        this.tokenSecurityService = tokenSecurityService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
        this.repairRequestRepository = repairRequestRepository;
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPasswordSubmit(@RequestParam String email,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) {
        try {
            tokenSecurityService.requestPasswordReset(email, request.getRemoteAddr());
            // Always show the same neutral message so we never reveal whether an email is registered
            redirectAttributes.addFlashAttribute("successMessage",
                    "If that email is registered, a password reset link has been sent.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam String token, Model model) {
        try {
            tokenSecurityService.validateResetToken(token);
            model.addAttribute("token", token);
            return "auth/reset-password";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/reset-password";
        }
    }

    @PostMapping("/reset-password")
    public String resetPasswordSubmit(@RequestParam String token,
                                      @RequestParam String newPassword,
                                      @RequestParam String confirmPassword,
                                      RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Passwords do not match.");
            return "redirect:/reset-password?token=" + token;
        }
        try {
            tokenSecurityService.resetPassword(token, newPassword);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your password has been updated. You may now sign in.");
            return "redirect:/login";
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/reset-password?token=" + token;
        }
    }

    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam String token, RedirectAttributes redirectAttributes) {
        try {
            tokenSecurityService.verifyEmail(token);
            redirectAttributes.addFlashAttribute("successMessage", "Email verified successfully! You can sign in.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/login";
    }

    @PostMapping("/resend-verification")
    public String resendVerification(@RequestParam String email,
                                     HttpServletRequest request,
                                     RedirectAttributes redirectAttributes) {
        try {
            tokenSecurityService.resendVerification(email, request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("successMessage",
                    "If an unverified account exists for that email, a verification link has been sent.");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/login";
    }

    @GetMapping("/oauth/select-role")
    public String oauthSelectRolePage(@AuthenticationPrincipal CustomUserDetails details) {
        if (details == null) {
            return "redirect:/login";
        }
        return "auth/oauth-select-role";
    }

    @PostMapping("/oauth/select-role")
    @Transactional
    public String oauthSelectRoleSubmit(@RequestParam String accountType,
                                        @AuthenticationPrincipal CustomUserDetails details,
                                        RedirectAttributes redirectAttributes) {
        if (details == null) {
            return "redirect:/login";
        }
        User user = userRepository.findById(details.getUserId()).orElseThrow();
        if (user.getRole().getRoleName() == RoleName.ADMIN || user.getRole().getRoleName() == RoleName.PLATFORM_OWNER) {
            throw new BusinessRuleException("Role cannot be changed for privileged accounts.");
        }

        if ("TECHNICIAN".equalsIgnoreCase(accountType)) {
            Role techRole = roleRepository.findByRoleName(RoleName.TECHNICIAN).orElseThrow();
            user.setRole(techRole);
            userRepository.save(user);

            if (technicianRepository.findByUserId(user.getId()).isEmpty()) {
                Technician tech = new Technician();
                tech.setUser(user);
                tech.setVerificationStatus(VerificationStatus.PENDING); // Requires Admin verification
                tech.setAvailability("Mon - Sat, 8:30 AM - 5:30 PM");
                technicianRepository.save(tech);
            }
            customerRepository.findByUserId(user.getId()).ifPresent(customer -> {
                if (repairRequestRepository.countByCustomerId(customer.getId()) == 0) {
                    customerRepository.delete(customer);
                }
            });
            // Refresh security context with updated role
            CustomUserDetails updated = new CustomUserDetails(user);
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(updated, null, updated.getAuthorities()));
            redirectAttributes.addFlashAttribute("successMessage",
                    "Technician profile created! It will appear in public search once verified by an Admin.");
            return "redirect:/technician/profile";
        } else if (!"CUSTOMER".equalsIgnoreCase(accountType)) {
            throw new BusinessRuleException("Only CUSTOMER or TECHNICIAN roles are allowed.");
        }

        return "redirect:/customer/dashboard";
    }
}
