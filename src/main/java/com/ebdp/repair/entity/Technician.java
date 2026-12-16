package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.VerificationStatus;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Technician profile linked one-to-one with a User account.
 * A technician is only visible for public booking when verified and active.
 */
@Entity
@Table(name = "technicians", indexes = {
        @Index(name = "idx_technician_verification", columnList = "verification_status")
})
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "technician_id")
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "bio", length = 800)
    private String bio;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "workshop_name", length = 150)
    private String workshopName;

    @Column(name = "workshop_address", length = 255)
    private String workshopAddress;

    @Column(name = "service_area", length = 150)
    private String serviceArea;

    @Column(name = "availability", length = 200)
    private String availability;

    @Column(name = "experience_years", nullable = false)
    private int experienceYears = 1;

    @Column(name = "available", nullable = false)
    private boolean available = true;

    @Column(name = "verification_document_path", length = 500)
    private String verificationDocumentPath;

    @OneToMany(mappedBy = "technician", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<TechnicianService> specialties = new ArrayList<>();

    public Technician() {
    }

    /**
     * Checks if this technician is eligible for public discovery and booking.
     */
    public boolean isEligibleForPublicBooking() {
        return verificationStatus == VerificationStatus.VERIFIED
                && available
                && user != null
                && user.isActive();
    }

    public boolean hasValidWorkshop() {
        return workshopName != null && !workshopName.isBlank()
                && workshopAddress != null && !workshopAddress.isBlank();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getWorkshopName() {
        return workshopName;
    }

    public void setWorkshopName(String workshopName) {
        this.workshopName = workshopName;
    }

    public String getWorkshopAddress() {
        return workshopAddress;
    }

    public void setWorkshopAddress(String workshopAddress) {
        this.workshopAddress = workshopAddress;
    }

    public String getServiceArea() {
        return serviceArea;
    }

    public void setServiceArea(String serviceArea) {
        this.serviceArea = serviceArea;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(int experienceYears) {
        this.experienceYears = experienceYears;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getVerificationDocumentPath() {
        return verificationDocumentPath;
    }

    public void setVerificationDocumentPath(String verificationDocumentPath) {
        this.verificationDocumentPath = verificationDocumentPath;
    }

    public List<TechnicianService> getSpecialties() {
        return specialties;
    }
}
