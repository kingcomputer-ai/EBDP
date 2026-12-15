package com.ebdp.repair.service;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;

/**
 * Manages sponsored advertisements with safe URL validation,
 * approval/scheduling controls, and privacy-safe impression/click tracking.
 */
@Service
public class AdvertisementService {

    private final AdvertisementRepository adRepository;
    private final AdvertisementImpressionRepository impressionRepository;
    private final AdvertisementClickRepository clickRepository;
    private final FinancialAuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final PaymentService paymentService;

    public AdvertisementService(AdvertisementRepository adRepository,
                                AdvertisementImpressionRepository impressionRepository,
                                AdvertisementClickRepository clickRepository,
                                FinancialAuditLogRepository auditLogRepository,
                                UserRepository userRepository,
                                PaymentService paymentService) {
        this.adRepository = adRepository;
        this.impressionRepository = impressionRepository;
        this.clickRepository = clickRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.paymentService = paymentService;
    }

    @Transactional
    public Advertisement createAdvertisement(Long actorUserId,
                                             String advertiserName,
                                             String title,
                                             String imageUrl,
                                             String destinationUrl,
                                             AdPlacement placement,
                                             BigDecimal price,
                                             LocalDateTime startDate,
                                             LocalDateTime endDate,
                                             boolean approved) {
        validateSafeUrl(destinationUrl, "Destination URL");
        validateSafeImageUrl(imageUrl);
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new BusinessRuleException("Advertisement end date must be after start date.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Advertisement price cannot be negative.");
        }

        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Advertisement ad = new Advertisement();
        ad.setAdvertiserName(advertiserName.trim());
        ad.setTitle(title.trim());
        ad.setImageUrl(imageUrl.trim());
        ad.setDestinationUrl(destinationUrl.trim());
        ad.setPlacement(placement);
        ad.setPrice(price);
        ad.setStartDate(startDate);
        ad.setEndDate(endDate);
        ad.setActive(true);
        ad.setApproved(approved);
        ad.setPaymentStatus(price.compareTo(BigDecimal.ZERO) == 0 ? PaymentStatus.CONFIRMED : PaymentStatus.PENDING);
        ad.setCreatedBy(actor);
        Advertisement saved = adRepository.save(ad);

        auditLogRepository.save(new FinancialAuditLog(actor, "CREATE_ADVERTISEMENT",
                "Created ad #" + saved.getId() + " for " + saved.getAdvertiserName() + " (ETB " + saved.getPrice() + ")"));
        return saved;
    }

    @Transactional
    public void confirmAdPayment(Long adId, Long actorUserId, String providerReference) {
        Advertisement ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Advertisement not found"));
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PaymentTransaction tx = paymentService.createPendingTransaction(
                actor, PaymentPurpose.ADVERTISEMENT, ad.getId(), ad.getPrice(), PaymentGatewayType.SANDBOX);
        paymentService.verifyAndConfirm(tx.getTransactionReference(), providerReference);

        ad.setPaymentStatus(PaymentStatus.CONFIRMED);
        ad.setApproved(true);
        adRepository.save(ad);
    }

    @Transactional
    public void toggleStatus(Long actorUserId, Long adId, boolean active, boolean approved) {
        Advertisement ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Advertisement not found"));
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ad.setActive(active);
        ad.setApproved(approved);
        adRepository.save(ad);
        auditLogRepository.save(new FinancialAuditLog(actor, "UPDATE_ADVERTISEMENT_STATUS",
                "Ad #" + ad.getId() + " active=" + active + ", approved=" + approved));
    }

    public List<Advertisement> getActiveApprovedAds(AdPlacement placement) {
        return adRepository.findActiveApprovedAds(placement, LocalDateTime.now());
    }

    @Transactional
    public void recordImpressions(List<Advertisement> ads, String viewerIp) {
        String ipHash = hashIp(viewerIp);
        for (Advertisement ad : ads) {
            impressionRepository.save(new AdvertisementImpression(ad, ipHash));
        }
    }

    @Transactional
    public String recordClickAndGetSafeRedirectUrl(Long adId, String viewerIp) {
        Advertisement ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Advertisement not found"));
        validateSafeUrl(ad.getDestinationUrl(), "Destination URL");
        clickRepository.save(new AdvertisementClick(ad, hashIp(viewerIp)));
        return ad.getDestinationUrl();
    }

    public List<Advertisement> getAllAds() {
        return adRepository.findAllByOrderByCreatedAtDesc();
    }

    public long getImpressionCount(Long adId) {
        return impressionRepository.countByAdvertisementId(adId);
    }

    public long getClickCount(Long adId) {
        return clickRepository.countByAdvertisementId(adId);
    }

    public long countActiveAds() {
        return adRepository.countActiveAds(LocalDateTime.now());
    }

    /**
     * Prevents javascript:, data:, or unsafe schemes (XSS / open redirect protection).
     */
    public void validateSafeUrl(String rawUrl, String fieldName) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new BusinessRuleException(fieldName + " is required.");
        }
        try {
            URI uri = URI.create(rawUrl.trim());
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                throw new BusinessRuleException(fieldName + " must start with http:// or https://.");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new BusinessRuleException(fieldName + " must have a valid host.");
            }
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException("Invalid " + fieldName + " format.");
        }
    }

    private void validateSafeImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new BusinessRuleException("Image URL is required.");
        }
        String trimmed = imageUrl.trim();
        if (trimmed.startsWith("/images/")) {
            return;
        }
        validateSafeUrl(trimmed, "Image URL");
    }

    private String hashIp(String ip) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((ip != null ? ip : "unknown").getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            return "unknown";
        }
    }
}
