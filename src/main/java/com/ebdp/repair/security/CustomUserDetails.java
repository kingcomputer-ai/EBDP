package com.ebdp.repair.security;

import com.ebdp.repair.entity.User;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.RoleName;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Bridges our User entity with both Spring Security form login (UserDetails)
 * and Google OAuth 2.0 login (OAuth2User).
 */
public class CustomUserDetails implements UserDetails, OAuth2User {

    private final Long userId;
    private final String fullName;
    private final String email;
    private final String passwordHash;
    private final RoleName roleName;
    private final boolean active;
    private final boolean emailVerified;
    private final Map<String, Object> attributes;
    private final boolean newlyCreatedOAuthUser;

    public CustomUserDetails(User user) {
        this(user, Collections.emptyMap(), false);
    }

    public CustomUserDetails(User user, Map<String, Object> attributes, boolean newlyCreatedOAuthUser) {
        this.userId = user.getId();
        this.fullName = user.getFullName();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();
        this.roleName = user.getRole().getRoleName();
        this.active = user.getAccountStatus() == AccountStatus.ACTIVE;
        this.emailVerified = user.isEmailVerified();
        this.attributes = attributes != null ? attributes : Collections.emptyMap();
        this.newlyCreatedOAuthUser = newlyCreatedOAuthUser;
    }

    public Long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public RoleName getRoleName() { return roleName; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isNewlyCreatedOAuthUser() { return newlyCreatedOAuthUser; }

    @Override
    public Map<String, Object> getAttributes() { return attributes; }

    @Override
    public String getName() { return email; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + roleName.name()));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return active; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return active; }
}
