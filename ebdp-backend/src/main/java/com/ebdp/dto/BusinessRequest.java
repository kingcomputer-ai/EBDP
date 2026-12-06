package com.ebdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BusinessRequest {

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotBlank(message = "Business name is required")
    @Size(max = 100, message = "Business name cannot exceed 100 characters")
    private String name;

    @Size(max = 2000, message = "Description is too long")
    private String description;

    @Size(max = 20, message = "Phone number is too long")
    private String phone;

    @Size(max = 150, message = "Address is too long")
    private String address;

    private String imageUrl;

    public BusinessRequest() {
    }

    public BusinessRequest(Long categoryId, String name, String description, String phone, String address) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.phone = phone;
        this.address = address;
    }

    public BusinessRequest(Long categoryId, String name, String description, String phone, String address, String imageUrl) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.phone = phone;
        this.address = address;
        this.imageUrl = imageUrl;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
