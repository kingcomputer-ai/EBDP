package com.ebdp.repair.entity;

import com.ebdp.repair.entity.enums.SubscriptionTier;
import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Configurable technician subscription plan (FREE, BASIC, PREMIUM).
 */
@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false, unique = true, length = 30)
    private SubscriptionTier tier;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "duration_days", nullable = false)
    private int durationDays = 30;

    @Column(name = "benefits", nullable = false, length = 600)
    private String benefits;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Long getId() { return id; }

    public SubscriptionTier getTier() { return tier; }
    public void setTier(SubscriptionTier tier) { this.tier = tier; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }

    public String getBenefits() { return benefits; }
    public void setBenefits(String benefits) { this.benefits = benefits; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
