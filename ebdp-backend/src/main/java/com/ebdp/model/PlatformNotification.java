package com.ebdp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "platform_notifications")
public class PlatformNotification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(nullable = false, length = 120)
    private String title;
    @Column(nullable = false, length = 1000)
    private String message;
    @Column(name = "read_at")
    private LocalDateTime readAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    public Long getId(){return id;}
    public User getUser(){return user;}
    public void setUser(User v){user=v;}
    public String getTitle(){return title;}
    public void setTitle(String v){title=v;}
    public String getMessage(){return message;}
    public void setMessage(String v){message=v;}
    public LocalDateTime getReadAt(){return readAt;}
    public void setReadAt(LocalDateTime v){readAt=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}