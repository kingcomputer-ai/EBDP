package com.ebdp.repair.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Form data for updating a customer's profile.
 */
public class CustomerProfileDto {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    private String phone;

    private String address;
    private String profileDetails;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getProfileDetails() { return profileDetails; }
    public void setProfileDetails(String profileDetails) { this.profileDetails = profileDetails; }
}
