package com.ebdp.controller;

import com.ebdp.dto.AuthResponse;
import com.ebdp.dto.LoginRequest;
import com.ebdp.dto.RegisterRequest;
import com.ebdp.model.User;
import com.ebdp.security.UserPrincipal;
import com.ebdp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            User user = userService.registerUser(request);
            AuthResponse response = new AuthResponse(
                    true,
                    "Registration successful! You can now log in.",
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole(), user.getPhone(), user.getProfileImage()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponse(false, "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
            User user = principal.getUser();

            AuthResponse response = new AuthResponse(
                    true,
                    "Login successful!",
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole(), user.getPhone(), user.getProfileImage()
            );
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(false, "Invalid username/email or password."));
        } catch (DisabledException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new AuthResponse(false, "Your account has been disabled by an administrator."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(false, "Authentication failed: " + e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthResponse(false, "Not authenticated"));
        }
        User user = principal.getUser();
        AuthResponse response = new AuthResponse(
                true,
                "Authenticated",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getPhone(),
                user.getProfileImage()
        );
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@AuthenticationPrincipal UserPrincipal principal, @RequestBody java.util.Map<String, String> body) {
        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        try {
            String email = body.get("email");
            String phone = body.get("phone");
            String profileImage = body.get("profileImage");
            User updated = userService.updateProfile(principal.getId(), email, phone, profileImage);
            principal.getUser().setEmail(updated.getEmail());
            principal.getUser().setPhone(updated.getPhone());
            principal.getUser().setProfileImage(updated.getProfileImage());
            return ResponseEntity.ok(new AuthResponse(true, "Profile updated successfully!", updated.getId(), updated.getUsername(), updated.getEmail(), updated.getRole(), updated.getPhone(), updated.getProfileImage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/username")
    public ResponseEntity<?> updateUsername(@AuthenticationPrincipal UserPrincipal principal,
                                             @RequestBody java.util.Map<String, String> body) {
        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        try {
            User updated = userService.updateUsername(principal.getId(), body.get("newUsername"), body.get("currentPassword"));
            principal.getUser().setUsername(updated.getUsername());
            return ResponseEntity.ok(new AuthResponse(true, "Username updated successfully!",
                    updated.getId(), updated.getUsername(), updated.getEmail(), updated.getRole(),
                    updated.getPhone(), updated.getProfileImage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserPrincipal principal, @RequestBody java.util.Map<String, String> body) {
        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        try {
            String currentPassword = body.get("currentPassword");
            String newPassword = body.get("newPassword");
            userService.changePassword(principal.getId(), currentPassword, newPassword);
            return ResponseEntity.ok(new AuthResponse(true, "Password changed successfully!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse(false, e.getMessage()));
        }
    }
}
