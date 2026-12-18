package com.ebdp.repair.controller;

import com.ebdp.repair.dto.RegisterRequestDto;
import com.ebdp.repair.entity.User;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.UserRepository;
import com.ebdp.repair.security.CustomUserDetails;
import com.ebdp.repair.service.RateLimitService;
import com.ebdp.repair.service.TokenSecurityService;
import com.ebdp.repair.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST Authentication & Health API for the decoupled HTML5/Vanilla JS frontend (Vercel).
 */
@RestController
@RequestMapping("/api")
public class RestAuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final UserRepository userRepository;
    private final TokenSecurityService tokenSecurityService;
    private final RateLimitService rateLimitService;

    public RestAuthController(AuthenticationManager authenticationManager,
                              UserService userService,
                              UserRepository userRepository,
                              TokenSecurityService tokenSecurityService,
                              RateLimitService rateLimitService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.userRepository = userRepository;
        this.tokenSecurityService = tokenSecurityService;
        this.rateLimitService = rateLimitService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "ebdp-repair");
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        rateLimitService.checkLimit("login:" + request.getRemoteAddr(), 10, 300);

        String email = payload.getOrDefault("email", "").trim();
        String password = payload.getOrDefault("password", "");
        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email and password are required."));
        }

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

            CustomUserDetails details = (CustomUserDetails) auth.getPrincipal();
            User user = userRepository.findById(details.getUserId()).orElseThrow();
            return ResponseEntity.ok(Map.of("user", toSafeUserMap(user)));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password, or account is suspended."));
        }
    }

    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDto dto) {
        try {
            User created = userService.registerPublicUser(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Account created successfully. Please check your email to verify your address.",
                    "user", toSafeUserMap(created)
            ));
        } catch (BusinessRuleException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/auth/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload, HttpServletRequest request) {
        try {
            String email = payload.getOrDefault("email", "");
            tokenSecurityService.requestPasswordReset(email, request.getRemoteAddr());
            return ResponseEntity.ok(Map.of(
                    "message", "If that email is registered, a password reset link has been sent."
            ));
        } catch (BusinessRuleException ex) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/auth/reset-password/validate")
    public ResponseEntity<?> validateResetToken(@RequestParam String token) {
        try {
            tokenSecurityService.validateResetToken(token);
            return ResponseEntity.ok(Map.of("valid", true));
        } catch (BusinessRuleException ex) {
            return ResponseEntity.badRequest().body(Map.of("valid", false, "error", ex.getMessage()));
        }
    }

    @PostMapping("/auth/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> payload) {
        String token = payload.getOrDefault("token", "");
        String newPassword = payload.getOrDefault("newPassword", "");
        try {
            tokenSecurityService.resetPassword(token, newPassword);
            return ResponseEntity.ok(Map.of("message", "Password updated successfully. You may now sign in."));
        } catch (BusinessRuleException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/auth/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal CustomUserDetails details) {
        if (details == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated."));
        }
        User user = userRepository.findById(details.getUserId()).orElseThrow();
        return ResponseEntity.ok(Map.of("user", toSafeUserMap(user)));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out safely."));
    }

    private Map<String, Object> toSafeUserMap(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", user.getId());
        map.put("fullName", user.getFullName());
        map.put("email", user.getEmail());
        map.put("role", user.getRole().getRoleName().name());
        map.put("emailVerified", user.isEmailVerified());
        map.put("profileImageUrl", user.getProfileImageUrl() != null ? user.getProfileImageUrl() : "");
        return map;
    }
}
