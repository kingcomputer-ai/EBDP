package com.ebdp.repair.service;

import com.ebdp.repair.entity.EmailVerificationToken;
import com.ebdp.repair.entity.PasswordResetToken;
import com.ebdp.repair.entity.User;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.repository.EmailVerificationTokenRepository;
import com.ebdp.repair.repository.PasswordResetTokenRepository;
import com.ebdp.repair.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Manages cryptographically secure, SHA-256-hashed, single-use, expiring tokens
 * for email verification and password recovery.
 */
@Service
public class TokenSecurityService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository verificationTokenRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final RateLimitService rateLimitService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Value("${app.frontend-url:}")
    private String frontendUrl;

    @Value("${app.security.reset-token-minutes:30}")
    private long resetTokenMinutes;

    @Value("${app.security.verify-token-hours:24}")
    private long verifyTokenHours;

    public TokenSecurityService(UserRepository userRepository,
                                EmailVerificationTokenRepository verificationTokenRepository,
                                PasswordResetTokenRepository resetTokenRepository,
                                PasswordEncoder passwordEncoder,
                                EmailService emailService,
                                RateLimitService rateLimitService) {
        this.userRepository = userRepository;
        this.verificationTokenRepository = verificationTokenRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.rateLimitService = rateLimitService;
    }

    @Transactional
    public String createAndSendVerificationToken(User user) {
        invalidateOldVerificationTokens(user.getId());
        String rawToken = generateSecureToken();

        EmailVerificationToken token = new EmailVerificationToken();
        token.setUser(user);
        token.setTokenHash(sha256(rawToken));
        token.setExpiresAt(LocalDateTime.now().plusHours(verifyTokenHours));
        verificationTokenRepository.save(token);

        String link = baseUrl + "/verify-email?token=" + rawToken;
        emailService.sendEmail(user.getEmail(),
                "Verify your EBDP Smart Repair email",
                "Hello " + user.getFullName() + ",\n\nPlease verify your email by visiting:\n" + link
                        + "\n\nThis link expires in " + verifyTokenHours + " hours.");
        return rawToken;
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BusinessRuleException("Verification token is missing.");
        }
        EmailVerificationToken token = verificationTokenRepository.findByTokenHash(sha256(rawToken.trim()))
                .orElseThrow(() -> new BusinessRuleException("Invalid email verification token."));
        if (token.isUsed() || token.isExpired()) {
            throw new BusinessRuleException("This verification link has expired or was already used.");
        }
        token.setUsed(true);
        token.setUsedAt(LocalDateTime.now());
        verificationTokenRepository.save(token);

        User user = token.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
    }

    @Transactional
    public void resendVerification(String email, String clientIp) {
        rateLimitService.checkLimit("resend:" + clientIp, 5, 300);
        if (email == null || email.isBlank()) {
            return;
        }
        userRepository.findByEmailIgnoreCase(email.trim())
                .filter(u -> !u.isEmailVerified())
                .ifPresent(this::createAndSendVerificationToken);
    }

    /**
     * Non-enumerating password reset request.
     * Handles both local-password users and Google-only users cleanly.
     */
    @Transactional
    public Optional<String> requestPasswordReset(String email, String clientIp) {
        rateLimitService.checkLimit("reset:" + clientIp, 5, 300);
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email.trim());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        String resetTargetBase = (frontendUrl != null && !frontendUrl.isBlank())
                ? frontendUrl.replaceAll("/+$", "") + "/pages/reset-password.html?token="
                : baseUrl.replaceAll("/+$", "") + "/reset-password?token=";

        if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            // Google-only user without a local password: explain recovery & optional local password setup
            String rawToken = createResetTokenEntity(user);
            String setupLink = resetTargetBase + rawToken;
            emailService.sendEmail(user.getEmail(),
                    "EBDP Smart Repair — Account Recovery (Google Sign-In)",
                    "Hello " + user.getFullName() + ",\n\n"
                            + "Your EBDP Smart Repair account uses Google Sign-In and does not have a local password yet.\n"
                            + "You can sign in directly using 'Continue with Google', or set a local password using this single-use link:\n"
                            + setupLink + "\n\nThis link expires in " + resetTokenMinutes + " minutes.\n\n"
                            + "SECURITY NOTICE: If you did not request this, please ignore this email.");
            return Optional.of(rawToken);
        }

        String rawToken = createResetTokenEntity(user);
        String resetLink = resetTargetBase + rawToken;
        emailService.sendEmail(user.getEmail(),
                "EBDP Smart Repair — Password Reset Request",
                "Hello " + user.getFullName() + ",\n\n"
                        + "We received a request to reset your EBDP Smart Repair account password.\n"
                        + "Click the secure single-use link below to set a new password:\n"
                        + resetLink + "\n\nThis link expires in " + resetTokenMinutes + " minutes.\n\n"
                        + "SECURITY NOTICE: If you did not request a password reset, you can safely ignore this email.");
        return Optional.of(rawToken);
    }

    public PasswordResetToken validateResetToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BusinessRuleException("Password reset token is missing.");
        }
        PasswordResetToken token = resetTokenRepository.findByTokenHash(sha256(rawToken.trim()))
                .orElseThrow(() -> new BusinessRuleException("Invalid password reset token."));
        if (token.isUsed()) {
            throw new BusinessRuleException("This password reset link has already been used.");
        }
        if (token.isExpired()) {
            throw new BusinessRuleException("This password reset link has expired.");
        }
        return token;
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessRuleException("New password must be at least 6 characters.");
        }
        PasswordResetToken token = validateResetToken(rawToken);
        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setEmailVerified(true);
        userRepository.save(user);

        token.setUsed(true);
        token.setUsedAt(LocalDateTime.now());
        resetTokenRepository.save(token);

        invalidateOldResetTokens(user.getId());
    }

    private String createResetTokenEntity(User user) {
        invalidateOldResetTokens(user.getId());
        String rawToken = generateSecureToken();
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(user);
        token.setTokenHash(sha256(rawToken));
        token.setExpiresAt(LocalDateTime.now().plusMinutes(resetTokenMinutes));
        resetTokenRepository.save(token);
        return rawToken;
    }

    private void invalidateOldResetTokens(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        for (PasswordResetToken old : resetTokenRepository.findByUserIdAndUsedFalse(userId)) {
            old.setUsed(true);
            old.setUsedAt(now);
            resetTokenRepository.save(old);
        }
    }

    private void invalidateOldVerificationTokens(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        for (EmailVerificationToken old : verificationTokenRepository.findByUserIdAndUsedFalse(userId)) {
            old.setUsed(true);
            old.setUsedAt(now);
            verificationTokenRepository.save(old);
        }
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
