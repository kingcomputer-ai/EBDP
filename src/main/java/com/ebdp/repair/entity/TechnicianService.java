package com.ebdp.repair.entity;

import jakarta.persistence.*;

/**
 * Bridge entity linking Technicians to RepairCategories with experience details.
 */
@Entity
@Table(name = "technician_services", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tech_category", columnNames = {"technician_id", "category_id"})
})
public class TechnicianService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "technician_service_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private Technician technician;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private RepairCategory category;

    @Column(name = "experience_details", length = 300)
    private String experienceDetails;

    public TechnicianService() {
    }

    public Long getId() {
        return id;
    }

    public Technician getTechnician() {
        return technician;
    }

    public void setTechnician(Technician technician) {
        this.technician = technician;
    }

    public RepairCategory getCategory() {
        return category;
    }

    public void setCategory(RepairCategory category) {
        this.category = category;
    }

    public String getExperienceDetails() {
        return experienceDetails;
    }

    public void setExperienceDetails(String experienceDetails) {
        this.experienceDetails = experienceDetails;
    }
}
