package com.ebdp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "technician_profiles")
public class TechnicianProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(length = 1200)
    private String description;

    @Column(length = 500)
    private String specializations;

    @Column(name = "workshop_name", length = 150)
    private String workshopName;

    @Column(name = "service_areas", length = 500)
    private String serviceAreas;

    @Column(length = 200)
    private String availability;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void beforeUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String value) { this.displayName = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public String getSpecializations() { return specializations; }
    public void setSpecializations(String value) { this.specializations = value; }
    public String getWorkshopName() { return workshopName; }
    public void setWorkshopName(String value) { this.workshopName = value; }
    public String getServiceAreas() { return serviceAreas; }
    public void setServiceAreas(String value) { this.serviceAreas = value; }
    public String getAvailability() { return availability; }
    public void setAvailability(String value) { this.availability = value; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}