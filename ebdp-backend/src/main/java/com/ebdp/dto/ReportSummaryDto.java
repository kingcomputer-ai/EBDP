package com.ebdp.dto;

import java.util.Map;

public class ReportSummaryDto {

    private long totalUsers;
    private long totalCustomers;
    private long totalOwners;
    private long totalAdmins;

    private long totalBusinesses;
    private long approvedBusinesses;
    private long pendingBusinesses;
    private long rejectedBusinesses;

    private long totalCategories;
    private long totalServices;
    private long totalReviews;

    private Map<String, Long> businessesByCategory;

    public ReportSummaryDto() {
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalOwners() {
        return totalOwners;
    }

    public void setTotalOwners(long totalOwners) {
        this.totalOwners = totalOwners;
    }

    public long getTotalAdmins() {
        return totalAdmins;
    }

    public void setTotalAdmins(long totalAdmins) {
        this.totalAdmins = totalAdmins;
    }

    public long getTotalBusinesses() {
        return totalBusinesses;
    }

    public void setTotalBusinesses(long totalBusinesses) {
        this.totalBusinesses = totalBusinesses;
    }

    public long getApprovedBusinesses() {
        return approvedBusinesses;
    }

    public void setApprovedBusinesses(long approvedBusinesses) {
        this.approvedBusinesses = approvedBusinesses;
    }

    public long getPendingBusinesses() {
        return pendingBusinesses;
    }

    public void setPendingBusinesses(long pendingBusinesses) {
        this.pendingBusinesses = pendingBusinesses;
    }

    public long getRejectedBusinesses() {
        return rejectedBusinesses;
    }

    public void setRejectedBusinesses(long rejectedBusinesses) {
        this.rejectedBusinesses = rejectedBusinesses;
    }

    public long getTotalCategories() {
        return totalCategories;
    }

    public void setTotalCategories(long totalCategories) {
        this.totalCategories = totalCategories;
    }

    public long getTotalServices() {
        return totalServices;
    }

    public void setTotalServices(long totalServices) {
        this.totalServices = totalServices;
    }

    public long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Map<String, Long> getBusinessesByCategory() {
        return businessesByCategory;
    }

    public void setBusinessesByCategory(Map<String, Long> businessesByCategory) {
        this.businessesByCategory = businessesByCategory;
    }
}
