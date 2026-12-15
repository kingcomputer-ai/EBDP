package com.ebdp.repair.service;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Administrative operations: technician verification, account supervision,
 * complaint handling, review moderation, and database-calculated statistics.
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final TechnicianRepository technicianRepository;
    private final RepairRequestRepository requestRepository;
    private final ComplaintRepository complaintRepository;
    private final ReviewRepository reviewRepository;
    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        TechnicianRepository technicianRepository,
                        RepairRequestRepository requestRepository,
                        ComplaintRepository complaintRepository,
                        ReviewRepository reviewRepository,
                        PaymentRepository paymentRepository,
                        AppointmentRepository appointmentRepository,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.technicianRepository = technicianRepository;
        this.requestRepository = requestRepository;
        this.complaintRepository = complaintRepository;
        this.reviewRepository = reviewRepository;
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
        this.notificationService = notificationService;
    }

    /**
     * Computes live dashboard totals directly from database queries (Report Section 7.1).
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countByAccountStatus(AccountStatus.ACTIVE));
        stats.put("totalTechnicians", technicianRepository.count());
        stats.put("verifiedTechnicians", technicianRepository.countByVerificationStatus(VerificationStatus.VERIFIED));
        stats.put("pendingTechnicians", technicianRepository.countByVerificationStatus(VerificationStatus.PENDING));
        stats.put("totalRequests", requestRepository.count());
        stats.put("pendingRequests", requestRepository.countByStatus(RepairStatus.PENDING));
        stats.put("inProgressRequests", requestRepository.countByStatus(RepairStatus.IN_PROGRESS));
        stats.put("completedRequests", requestRepository.countByStatus(RepairStatus.COMPLETED));
        stats.put("openComplaints", complaintRepository.countByComplaintStatus(ComplaintStatus.OPEN));
        BigDecimal totalPayments = paymentRepository.sumTotalPayments();
        stats.put("totalPayments", totalPayments != null ? totalPayments : BigDecimal.ZERO);
        return stats;
    }

    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }

    @Transactional
    public void verifyTechnician(Long technicianId, VerificationStatus status) {
        Technician tech = technicianRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));
        tech.setVerificationStatus(status);
        technicianRepository.save(tech);

        String message = switch (status) {
            case VERIFIED -> "Congratulations! Your technician profile has been verified and is now visible to customers.";
            case REJECTED -> "Your technician verification application was not approved. Please update your details.";
            case PENDING -> "Your technician verification status was set back to pending.";
        };
        notificationService.notifyUser(tech.getUser(), "Verification Status Updated", message);
    }

    public List<RepairRequest> getAllRequests() {
        return requestRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAllByOrderByScheduledDatetimeDesc();
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void updateComplaint(Long complaintId, ComplaintStatus status, String adminNotes) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        complaint.setComplaintStatus(status);
        complaint.setAdminNotes(adminNotes);
        complaintRepository.save(complaint);

        notificationService.notifyUser(complaint.getCustomer().getUser(),
                "Complaint #" + complaint.getId() + " Updated",
                "Status changed to " + status + ".");
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void moderateReview(Long reviewId, ModerationStatus status) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setModerationStatus(status);
        reviewRepository.save(review);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAllByOrderByPaidAtDesc();
    }
}
