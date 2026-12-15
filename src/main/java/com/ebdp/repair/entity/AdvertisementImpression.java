package com.ebdp.repair.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "advertisement_impressions", indexes = {
        @Index(name = "idx_ad_imp_ad", columnList = "ad_id")
})
public class AdvertisementImpression {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "impression_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ad_id", nullable = false)
    private Advertisement advertisement;

    @Column(name = "viewer_ip_hash", length = 64)
    private String viewerIpHash;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public AdvertisementImpression() {}

    public AdvertisementImpression(Advertisement advertisement, String viewerIpHash) {
        this.advertisement = advertisement;
        this.viewerIpHash = viewerIpHash;
    }

    public Long getId() { return id; }
    public Advertisement getAdvertisement() { return advertisement; }
    public String getViewerIpHash() { return viewerIpHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
