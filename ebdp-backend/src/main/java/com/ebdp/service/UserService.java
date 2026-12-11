package com.ebdp.service;

import com.ebdp.dto.RegisterRequest;
import com.ebdp.model.Role;
import com.ebdp.model.User;
import com.ebdp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        Optional<User> byUser = userRepository.findByUsername(identifier);
        if (byUser.isPresent()) {
            return byUser;
        }
        return userRepository.findByEmail(identifier);
    }

    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username '" + request.getUsername() + "' is already taken.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email '" + request.getEmail() + "' is already registered.");
        }

        Role role = request.getRole();
        if (role == null || role == Role.ADMIN) {
            // ADMIN cannot self-register through public form
            role = Role.CUSTOMER;
        }

        User user = new User(
                request.getUsername(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword()),
                role
        );
        return userRepository.save(user);
    }

    @Transactional
    public User toggleUserEnabled(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Prevent disabling the master admin
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new IllegalStateException("Primary administrator cannot be disabled.");
        }

        user.setEnabled(!user.isEnabled());
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(Long id, String email, String phone, String profileImage) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        if (email != null && !email.trim().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(email.trim())) {
                throw new IllegalArgumentException("Email '" + email + "' is already registered to another account.");
            }
            user.setEmail(email.trim());
        }
        if (phone != null) {
            String normalizedPhone = phone.trim();
            if (normalizedPhone.length() > 30) throw new IllegalArgumentException("Phone number must be 30 characters or fewer.");
            user.setPhone(normalizedPhone.isEmpty() ? null : normalizedPhone);
        }
        if (profileImage != null) {
            if (!profileImage.isEmpty() && (!profileImage.matches("^data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$") || profileImage.length() > 350000)) {
                throw new IllegalArgumentException("Profile image must be a valid JPG, PNG, or WEBP image under 250 KB after compression.");
            }
            user.setProfileImage(profileImage.isEmpty() ? null : profileImage);
        }
        return userRepository.save(user);
    }

    @Transactional
    public User updateUsername(Long id, String newUsername, String currentPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newUsername == null) throw new IllegalArgumentException("New username is required.");
        String normalized = newUsername.trim();
        if (normalized.length() < 3 || normalized.length() > 50 || !normalized.matches("^[A-Za-z0-9_.-]+$")) {
            throw new IllegalArgumentException("Username must be 3-50 characters and use only letters, numbers, dots, underscores, or hyphens.");
        }
        if (!normalized.equalsIgnoreCase(user.getUsername()) && userRepository.existsByUsername(normalized)) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        user.setUsername(normalized);
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long id, String currentPassword, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password does not match.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public long countAllUsers() {
        return userRepository.count();
    }

    public long countByRole(Role role) {
        return userRepository.countByRole(role);
    }
}
