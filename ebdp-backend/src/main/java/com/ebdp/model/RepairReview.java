package com.ebdp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_reviews", uniqueConstraints = @UniqueConstraint(columnNames = "repair_request_id"))
public class RepairReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repair_request_id", nullable = false, unique = true)
    private RepairRequest repairRequest;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "technician_id", nullable = false)
    private User technician;
    @Min(1) @Max(5)
    @Column(nullable = false)
    private int rating;
    @Size(max = 1000)
    @Column(length = 1000)
    private String comment;
    @Column(nullable = false)
    private boolean approved = false;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public RepairRequest getRepairRequest() { return repairRequest; }
    public void setRepairRequest(RepairRequest value) { repairRequest = value; }
    public User getCustomer() { return customer; }
    public void setCustomer(User value) { customer = value; }
    public User getTechnician() { return technician; }
    public void setTechnician(User value) { technician = value; }
    public int getRating() { return rating; }
    public void setRating(int value) { rating = value; }
    public String getComment() { return comment; }
    public void setComment(String value) { comment = value; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean value) { approved = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}