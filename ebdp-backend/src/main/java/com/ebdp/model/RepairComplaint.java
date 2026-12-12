package com.ebdp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_complaints")
public class RepairComplaint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repair_request_id", nullable = false)
    private RepairRequest repairRequest;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;
    @NotBlank @Size(max = 1500)
    @Column(nullable = false, length = 1500)
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private ComplaintStatus status = ComplaintStatus.OPEN;
    @Column(name = "admin_note", length = 1000)
    private String adminNote;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
    @PreUpdate public void updateTimestamp() { updatedAt = LocalDateTime.now(); }
    public Long getId(){return id;}
    public RepairRequest getRepairRequest(){return repairRequest;}
    public void setRepairRequest(RepairRequest v){repairRequest=v;}
    public User getCustomer(){return customer;}
    public void setCustomer(User v){customer=v;}
    public String getDescription(){return description;}
    public void setDescription(String v){description=v;}
    public ComplaintStatus getStatus(){return status;}
    public void setStatus(ComplaintStatus v){status=v;}
    public String getAdminNote(){return adminNote;}
    public void setAdminNote(String v){adminNote=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;}
}