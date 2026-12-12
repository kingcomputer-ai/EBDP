package com.ebdp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="repair_payments")
public class RepairPayment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="repair_request_id",nullable=false)
    private RepairRequest repairRequest;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="customer_id",nullable=false)
    private User customer;
    @Column(nullable=false,precision=10,scale=2)
    private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=24)
    private PaymentMethod method;
    @Column(length=120)
    private String reference;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
    private PaymentRecordStatus status=PaymentRecordStatus.PENDING;
    @Column(name="submitted_at",nullable=false,updatable=false)
    private LocalDateTime submittedAt=LocalDateTime.now();
    @Column(name="reviewed_at")
    private LocalDateTime reviewedAt;
    public Long getId(){return id;}
    public RepairRequest getRepairRequest(){return repairRequest;}
    public void setRepairRequest(RepairRequest v){repairRequest=v;}
    public User getCustomer(){return customer;}
    public void setCustomer(User v){customer=v;}
    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal v){amount=v;}
    public PaymentMethod getMethod(){return method;}
    public void setMethod(PaymentMethod v){method=v;}
    public String getReference(){return reference;}
    public void setReference(String v){reference=v;}
    public PaymentRecordStatus getStatus(){return status;}
    public void setStatus(PaymentRecordStatus v){status=v;}
    public LocalDateTime getSubmittedAt(){return submittedAt;}
    public LocalDateTime getReviewedAt(){return reviewedAt;}
    public void setReviewedAt(LocalDateTime v){reviewedAt=v;}
}