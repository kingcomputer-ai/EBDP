package com.ebdp.repair.entity;

import jakarta.persistence.*;

/**
 * Repair service category (e.g., Computer & Laptop Repair, Mobile Phone Repair).
 */
@Entity
@Table(name = "repair_categories")
public class RepairCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(name = "category_name", nullable = false, unique = true, length = 120)
    private String categoryName;

    @Column(name = "description", length = 400)
    private String description;

    @Column(name = "icon_class", length = 60)
    private String iconClass = "bi-tools";

    @Column(name = "image_url", length = 255)
    private String imageUrl = "/images/cat-other.jpg";

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public RepairCategory() {
    }

    public RepairCategory(String categoryName, String description, String iconClass, String imageUrl) {
        this.categoryName = categoryName;
        this.description = description;
        this.iconClass = iconClass;
        this.imageUrl = (imageUrl != null && !imageUrl.isBlank()) ? imageUrl : "/images/cat-other.jpg";
    }

    public Long getId() {
        return id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconClass() {
        return iconClass;
    }

    public void setIconClass(String iconClass) {
        this.iconClass = iconClass;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
