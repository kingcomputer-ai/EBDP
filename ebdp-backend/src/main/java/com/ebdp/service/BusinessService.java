package com.ebdp.service;

import com.ebdp.dto.BusinessRequest;
import com.ebdp.dto.ServiceRequest;
import com.ebdp.model.*;
import com.ebdp.repository.BusinessRepository;
import com.ebdp.repository.CategoryRepository;
import com.ebdp.repository.ReviewRepository;
import com.ebdp.repository.ServiceItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final CategoryRepository categoryRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final ReviewRepository reviewRepository;

    public BusinessService(BusinessRepository businessRepository,
                           CategoryRepository categoryRepository,
                           ServiceItemRepository serviceItemRepository,
                           ReviewRepository reviewRepository) {
        this.businessRepository = businessRepository;
        this.categoryRepository = categoryRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.reviewRepository = reviewRepository;
    }

    // Public search for APPROVED businesses
    public List<Business> getApprovedBusinesses(Long categoryId, String query) {
        List<Business> list;
        if (categoryId != null && categoryId > 0 && query != null && !query.trim().isEmpty()) {
            list = businessRepository.searchApprovedByCategoryAndKeyword(BusinessStatus.APPROVED, categoryId, query.trim());
        } else if (categoryId != null && categoryId > 0) {
            list = businessRepository.findByStatusAndCategoryId(BusinessStatus.APPROVED, categoryId);
        } else if (query != null && !query.trim().isEmpty()) {
            list = businessRepository.searchApprovedByKeyword(BusinessStatus.APPROVED, query.trim());
        } else {
            list = businessRepository.findByStatus(BusinessStatus.APPROVED);
        }

        populateRatings(list);
        return list;
    }

    public Optional<Business> getBusinessById(Long id) {
        Optional<Business> businessOpt = businessRepository.findById(id);
        businessOpt.ifPresent(this::populateRating);
        return businessOpt;
    }

    // Business Owner operations
    public List<Business> getBusinessesByOwner(User owner) {
        List<Business> list = businessRepository.findByOwner(owner);
        populateRatings(list);
        return list;
    }

    @Transactional
    public Business createBusiness(BusinessRequest request, User owner) {
        // BR2: Only OWNER role can create businesses
        if (owner.getRole() != Role.OWNER) {
            throw new IllegalStateException("Only business owners can create a business profile.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + request.getCategoryId()));

        // BR1: A new business has status PENDING
        Business business = new Business(
                owner,
                category,
                request.getName().trim(),
                request.getDescription(),
                request.getPhone(),
                request.getAddress()
        );
        business.setStatus(BusinessStatus.PENDING);
        business.setRejectionReason(null);
        if (request.getImageUrl() != null) {
            business.setImageUrl(request.getImageUrl().isBlank() ? null : request.getImageUrl());
        }

        return businessRepository.save(business);
    }

    @Transactional
    public Business updateBusiness(Long id, BusinessRequest request, User user) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Business not found with id: " + id));

        // BR6: Only the owner of a business, or an administrator, may edit that business
        if (user.getRole() != Role.ADMIN && !business.getOwner().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to edit this business.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + request.getCategoryId()));

        business.setName(request.getName().trim());
        business.setDescription(request.getDescription());
        business.setPhone(request.getPhone());
        business.setAddress(request.getAddress());
        business.setCategory(category);
        if (request.getImageUrl() != null) {
            business.setImageUrl(request.getImageUrl().isBlank() ? null : request.getImageUrl());
        }

        // BR8: If a rejected business is edited, it may be resubmitted back to PENDING
        if (business.getStatus() == BusinessStatus.REJECTED) {
            business.setStatus(BusinessStatus.PENDING);
            business.setRejectionReason(null);
        }

        return businessRepository.save(business);
    }

    // Services management (FR8)
    public List<ServiceItem> getServicesByBusinessId(Long businessId) {
        return serviceItemRepository.findByBusinessId(businessId);
    }

    @Transactional
    public ServiceItem addService(Long businessId, ServiceRequest request, User user) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new IllegalArgumentException("Business not found with id: " + businessId));

        if (user.getRole() != Role.ADMIN && !business.getOwner().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to add services to this business.");
        }

        ServiceItem item = new ServiceItem(
                business,
                request.getName().trim(),
                request.getDescription(),
                request.getPriceInfo()
        );
        return serviceItemRepository.save(item);
    }

    @Transactional
    public ServiceItem updateService(Long serviceId, ServiceRequest request, User user) {
        ServiceItem item = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Service not found with id: " + serviceId));

        Business business = item.getBusiness();
        if (user.getRole() != Role.ADMIN && !business.getOwner().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to update this service.");
        }

        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setPriceInfo(request.getPriceInfo());
        return serviceItemRepository.save(item);
    }

    @Transactional
    public void deleteService(Long serviceId, User user) {
        ServiceItem item = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Service not found with id: " + serviceId));

        Business business = item.getBusiness();
        if (user.getRole() != Role.ADMIN && !business.getOwner().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to delete this service.");
        }

        serviceItemRepository.delete(item);
    }

    // Admin operations (FR9)
    public List<Business> getAllBusinesses() {
        List<Business> list = businessRepository.findAll();
        populateRatings(list);
        return list;
    }

    public List<Business> getBusinessesByStatus(BusinessStatus status) {
        List<Business> list = businessRepository.findByStatus(status);
        populateRatings(list);
        return list;
    }

    @Transactional
    public Business approveBusiness(Long id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Business not found with id: " + id));

        business.setStatus(BusinessStatus.APPROVED);
        business.setRejectionReason(null);
        return businessRepository.save(business);
    }

    @Transactional
    public Business rejectBusiness(Long id, String reason) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Business not found with id: " + id));

        business.setStatus(BusinessStatus.REJECTED);
        business.setRejectionReason(reason);
        return businessRepository.save(business);
    }

    public long countBusinesses() {
        return businessRepository.count();
    }

    public long countByStatus(BusinessStatus status) {
        return businessRepository.countByStatus(status);
    }

    private void populateRatings(List<Business> businesses) {
        for (Business b : businesses) {
            populateRating(b);
        }
    }

    private void populateRating(Business b) {
        Double avg = reviewRepository.getAverageRatingForBusiness(b.getId());
        Integer count = reviewRepository.countByBusinessId(b.getId());
        b.setAverageRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        b.setReviewCount(count != null ? count : 0);
    }
}
