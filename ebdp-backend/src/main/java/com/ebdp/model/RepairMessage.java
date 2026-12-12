package com.ebdp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_messages")
public class RepairMessage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repair_request_id", nullable = false)
    private RepairRequest repairRequest;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;
    @NotBlank @Size(max = 2000)
    @Column(nullable = false, length = 2000)
    private String body;
    @Column(name = "read_at")
    private LocalDateTime readAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    public Long getId(){return id;}
    public RepairRequest getRepairRequest(){return repairRequest;}
    public void setRepairRequest(RepairRequest v){repairRequest=v;}
    public User getSender(){return sender;}
    public void setSender(User v){sender=v;}
    public User getRecipient(){return recipient;}
    public void setRecipient(User v){recipient=v;}
    public String getBody(){return body;}
    public void setBody(String v){body=v;}
    public LocalDateTime getReadAt(){return readAt;}
    public void setReadAt(LocalDateTime v){readAt=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}