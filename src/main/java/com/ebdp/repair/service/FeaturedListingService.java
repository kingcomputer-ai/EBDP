package com.ebdp.repair.service;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Manages paid Featured Technician Listing campaigns with clear "Sponsored / Featured"
 * labeling, verified-only eligibility, payment gating, and automatic expiration.
 */
@Service
public class FeaturedListingService {

    private static final BigDecimal DEFAULT_WEEKLY_PRICE = new BigDecimal("150.00");

    private final FeaturedListingRepository featuredRepository;
    private final TechnicianRepository technicianRepository;
    private final PaymentService paymentService;
    private final NotificationService notificationService;

    public FeaturedListingService(FeaturedListingRepository featuredRepository,
                                  TechnicianRepository technicianRepository,
                                  PaymentService paymentService,
                                  NotificationService notificationService) {
        this.featuredRepository = featuredRepository;
        this.technicianRepository = technicianRepository;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
    }

    @Transactional
    public FeaturedListing createCampaign(Long technicianUserId,
                                          String campaignTitle,
                                          int durationDays,
                                          PaymentGatewayType gatewayType) {
        Technician tech = technicianRepository.findByUserId(technicianUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician profile not found"));
        if (!tech.isEligibleForPublicBooking()) {
            throw new BusinessRuleException("Only verified, active, and available technicians can purchase featured listings.");
        }
        if (durationDays < 1 || durationDays > 90) {
            throw new BusinessRuleException("Campaign duration must be between 1 and 90 days.");
        }

        BigDecimal price = DEFAULT_WEEKLY_PRICE
                .multiply(BigDecimal.valueOf(Math.max(1, Math.ceil(durationDays / 7.0))));

        LocalDateTime now = LocalDateTime.now();
        FeaturedListing listing = new FeaturedListing();
        listing.setTechnician(tech);
        listing.setCampaignTitle((campaignTitle != null && !campaignTitle.isBlank())
                ? campaignTitle.trim()
                : tech.getWorkshopName() + " Featured Promotion");
        listing.setPrice(price);
        listing.setStartDate(now);
        listing.setExpiryDate(now.plusDays(durationDays));
        listing.setStatus(CampaignStatus.PENDING_PAYMENT);
        listing.setPaymentStatus(PaymentStatus.PENDING);
        FeaturedListing saved = featuredRepository.save(listing);

        PaymentTransaction tx = paymentService.createPendingTransaction(
                tech.getUser(), PaymentPurpose.FEATURED_LISTING, saved.getId(), price, gatewayType);
        saved.setPaymentTransactionRef(tx.getTransactionReference());
        return featuredRepository.save(saved);
    }

    @Transactional
    public FeaturedListing confirmCampaignPayment(Long featuredId, Long technicianUserId, String providerReference) {
        FeaturedListing listing = featuredRepository.findById(featuredId)
                .orElseThrow(() -> new ResourceNotFoundException("Featured campaign not found"));
        if (!listing.getTechnician().getUser().getId().equals(technicianUserId)) {
            throw new BusinessRuleException("You can only confirm your own featured campaign.");
        }
        paymentService.verifyAndConfirm(listing.getPaymentTransactionRef(), providerReference);

        long days = java.time.Duration.between(listing.getStartDate(), listing.getExpiryDate()).toDays();
        LocalDateTime now = LocalDateTime.now();
        listing.setStartDate(now);
        listing.setExpiryDate(now.plusDays(Math.max(1, days)));
        listing.setStatus(CampaignStatus.ACTIVE);
        listing.setPaymentStatus(PaymentStatus.CONFIRMED);
        FeaturedListing saved = featuredRepository.save(listing);

        notificationService.notifyUser(listing.getTechnician().getUser(),
                "Featured Campaign Active",
                "Your featured listing '" + saved.getCampaignTitle() + "' is active until "
                        + saved.getExpiryDate().toLocalDate() + ".");
        return saved;
    }

    @Transactional
    public int expireOverdueCampaigns() {
        List<FeaturedListing> overdue = featuredRepository
                .findByStatusAndExpiryDateBefore(CampaignStatus.ACTIVE, LocalDateTime.now());
        for (FeaturedListing item : overdue) {
            item.setStatus(CampaignStatus.EXPIRED);
            featuredRepository.save(item);
            notificationService.notifyUser(item.getTechnician().getUser(),
                    "Featured Campaign Expired",
                    "Your featured listing '" + item.getCampaignTitle() + "' has ended.");
        }
        return overdue.size();
    }

    public List<FeaturedListing> getActiveFeaturedListings() {
        expireOverdueCampaigns();
        return featuredRepository
                .findByStatusAndExpiryDateAfterOrderByStartDateDesc(CampaignStatus.ACTIVE, LocalDateTime.now())
                .stream()
                .filter(f -> f.getTechnician().isEligibleForPublicBooking())
                .toList();
    }

    public List<FeaturedListing> getTechnicianCampaigns(Long technicianId) {
        return featuredRepository.findByTechnicianIdOrderByCreatedAtDesc(technicianId);
    }

    public long countActiveCampaigns() {
        expireOverdueCampaigns();
        return featuredRepository.countByStatus(CampaignStatus.ACTIVE);
    }
}
