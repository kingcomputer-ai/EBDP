package com.ebdp.repair.security;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.RoleName;
import com.ebdp.repair.repository.*;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.Optional;

/**
 * Handles Google OAuth 2.0 user authentication, safe verified-email account linking,
 * duplicate prevention, and default CUSTOMER provisioning (never ADMIN/PLATFORM_OWNER).
 */
@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CustomerRepository customerRepository;
    private final OAuthAccountRepository oAuthAccountRepository;

    public CustomOAuth2UserService(UserRepository userRepository,
                                   RoleRepository roleRepository,
                                   CustomerRepository customerRepository,
                                   OAuthAccountRepository oAuthAccountRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.customerRepository = customerRepository;
        this.oAuthAccountRepository = oAuthAccountRepository;
    }

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        return processOAuthUser(
                userRequest.getClientRegistration().getRegistrationId(),
                oauth2User.getAttributes());
    }

    /**
     * Extracted for clean unit/integration testing of Google OAuth linking and role safety.
     */
    @Transactional
    public CustomUserDetails processOAuthUser(String provider, Map<String, Object> attributes) {
        String providerUserId = String.valueOf(attributes.get("sub"));
        String email = attributes.get("email") != null ? String.valueOf(attributes.get("email")).trim().toLowerCase() : null;
        String fullName = attributes.get("name") != null ? String.valueOf(attributes.get("name")).trim() : "Google User";
        String picture = attributes.get("picture") != null ? String.valueOf(attributes.get("picture")).trim() : null;
        Boolean emailVerifiedAttr = attributes.get("email_verified") instanceof Boolean b ? b : Boolean.FALSE;

        if (email == null || email.isBlank() || !Boolean.TRUE.equals(emailVerifiedAttr)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("unverified_email"),
                    "Google account must have a verified email address.");
        }

        // 1. Existing OAuth link?
        Optional<OAuthAccount> existingLink = oAuthAccountRepository
                .findByProviderAndProviderUserId(provider, providerUserId);
        if (existingLink.isPresent()) {
            User linkedUser = existingLink.get().getUser();
            if (!linkedUser.isActive()) {
                throw new OAuth2AuthenticationException(new OAuth2Error("account_suspended"), "Account is suspended.");
            }
            return new CustomUserDetails(linkedUser, attributes, false);
        }

        // 2. Existing user with matching verified email -> link safely (never elevate to ADMIN)
        Optional<User> existingUserOpt = userRepository.findByEmailIgnoreCase(email);
        if (existingUserOpt.isPresent()) {
            User existingUser = existingUserOpt.get();
            if (!existingUser.isActive()) {
                throw new OAuth2AuthenticationException(new OAuth2Error("account_suspended"), "Account is suspended.");
            }
            if (existingUser.getRole().getRoleName() == RoleName.ADMIN
                    || existingUser.getRole().getRoleName() == RoleName.OWNER
                    || existingUser.getRole().getRoleName() == RoleName.PLATFORM_OWNER) {
                throw new OAuth2AuthenticationException(
                        new OAuth2Error("privileged_oauth_blocked"),
                        "Privileged ADMIN / PLATFORM_OWNER accounts must sign in with password authentication.");
            }
            existingUser.setEmailVerified(true);
            if ((existingUser.getProfileImageUrl() == null || existingUser.getProfileImageUrl().isBlank())
                    && picture != null && picture.startsWith("https://")) {
                existingUser.setProfileImageUrl(picture);
            }
            userRepository.save(existingUser);
            linkOAuth(existingUser, provider, providerUserId, email);
            return new CustomUserDetails(existingUser, attributes, false);
        }

        // 3. First-time Google user -> create CUSTOMER account (never ADMIN)
        Role customerRole = roleRepository.findByRoleName(RoleName.CUSTOMER)
                .orElseThrow(() -> new IllegalStateException("CUSTOMER role missing"));
        User newUser = new User();
        newUser.setRole(customerRole);
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPhone("Not provided");
        newUser.setPasswordHash(null); // Google-only user
        newUser.setEmailVerified(true);
        if (picture != null && picture.startsWith("https://")) {
            newUser.setProfileImageUrl(picture);
        }
        newUser.setAccountStatus(AccountStatus.ACTIVE);
        User savedUser = userRepository.save(newUser);

        Customer customer = new Customer();
        customer.setUser(savedUser);
        customerRepository.save(customer);

        linkOAuth(savedUser, provider, providerUserId, email);
        return new CustomUserDetails(savedUser, attributes, true);
    }

    private void linkOAuth(User user, String provider, String providerUserId, String email) {
        OAuthAccount account = new OAuthAccount();
        account.setUser(user);
        account.setProvider(provider);
        account.setProviderUserId(providerUserId);
        account.setEmail(email);
        oAuthAccountRepository.save(account);
    }
}
