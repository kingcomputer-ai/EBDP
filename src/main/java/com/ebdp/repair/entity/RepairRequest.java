package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.RepairStatus;
import com.ebdp.repair.entity.enums.ServiceMode;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Central entity representing a customer's repair request and its current lifecycle status.
 */
@Entity
@Table(name = "repair_requests", indexes = {
        @Index(name = "idx_req_customer", columnList = "customer_id"),
        @Index(name = "idx_req_technician", columnList = "technician_id"),
        @Index(name = "idx_req_status", columnList = "status")
})
public class RepairRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "technician_id")
    private Technician technician;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private RepairCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_mode", nullable = false, length = 30)
    private ServiceMode serviceMode;

    @Column(name = "service_location", length = 255)
    private String serviceLocation;

    @Column(name = "workshop_details", length = 255)
    private String workshopDetails;

    @Column(name = "problem_title", length = 150)
    private String problemTitle;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "problem_image_path", length = 500)
    private String problemImagePath;

    @Column(name = "preferred_datetime", nullable = false)
    private LocalDateTime preferredDatetime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RepairStatus status = RepairStatus.PENDING;

    public RepairRequest() {
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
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

    public ServiceMode getServiceMode() {
        return serviceMode;
    }

    public void setServiceMode(ServiceMode serviceMode) {
        this.serviceMode = serviceMode;
    }

    public String getServiceLocation() {
        return serviceLocation;
    }

    public void setServiceLocation(String serviceLocation) {
        this.serviceLocation = serviceLocation;
    }

    public String getWorkshopDetails() {
        return workshopDetails;
    }

    public void setWorkshopDetails(String workshopDetails) {
        this.workshopDetails = workshopDetails;
    }

    public String getProblemTitle() {
        return problemTitle;
    }

    public void setProblemTitle(String problemTitle) {
        this.problemTitle = problemTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProblemImagePath() {
        return problemImagePath;
    }

    public void setProblemImagePath(String problemImagePath) {
        this.problemImagePath = problemImagePath;
    }

    public LocalDateTime getPreferredDatetime() {
        return preferredDatetime;
    }

    public void setPreferredDatetime(LocalDateTime preferredDatetime) {
        this.preferredDatetime = preferredDatetime;
    }

    public RepairStatus getStatus() {
        return status;
    }

    public void setStatus(RepairStatus status) {
        this.status = status;
    }
}
