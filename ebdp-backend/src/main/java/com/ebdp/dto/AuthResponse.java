package com.ebdp.dto;

import com.ebdp.model.Role;

public class AuthResponse {

    private boolean success;
    private String message;
    private Long id;
    private String username;
    private String email;
    private Role role;
    private String phone;
    private String profileImage;

    public AuthResponse() {
    }

    public AuthResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public AuthResponse(boolean success, String message, Long id, String username, String email, Role role) {
        this(success, message, id, username, email, role, null, null);
    }

    public AuthResponse(boolean success, String message, Long id, String username, String email, Role role, String phone, String profileImage) {
        this.success = success;
        this.message = message;
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.phone = phone;
        this.profileImage = profileImage;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }

    public String getProfileImage() { return profileImage; }

    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
