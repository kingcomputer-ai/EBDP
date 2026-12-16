package com.ebdp.repair.service;

import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Comparator;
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
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final RepairRequestRepository requestRepository;
    private final RepairCategoryRepository categoryRepository;
    private final RepairStatusHistoryRepository historyRepository;
    private final ComplaintRepository complaintRepository;
    private final ReviewRepository reviewRepository;
    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        CustomerRepository customerRepository,
                        TechnicianRepository technicianRepository,
                        RepairRequestRepository requestRepository,
                        RepairCategoryRepository categoryRepository,
                        RepairStatusHistoryRepository historyRepository,
                        ComplaintRepository complaintRepository,
                        ReviewRepository reviewRepository,
                        PaymentRepository paymentRepository,
                        AppointmentRepository appointmentRepository,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
        this.requestRepository = requestRepository;
        this.categoryRepository = categoryRepository;
        this.historyRepository = historyRepository;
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
        stats.put("totalCustomers", customerRepository.count());
        stats.put("totalTechnicians", technicianRepository.count());
        stats.put("verifiedTechnicians", technicianRepository.countByVerificationStatus(VerificationStatus.VERIFIED));
        stats.put("pendingTechnicians", technicianRepository.countByVerificationStatus(VerificationStatus.PENDING));
        stats.put("totalRequests", requestRepository.count());
        stats.put("pendingRequests", requestRepository.countByStatus(RepairStatus.PENDING));
        long activeRequests = requestRepository.countByStatus(RepairStatus.ACCEPTED)
                + requestRepository.countByStatus(RepairStatus.ESTIMATE_SENT)
                + requestRepository.countByStatus(RepairStatus.CUSTOMER_CONFIRMED)
                + requestRepository.countByStatus(RepairStatus.IN_PROGRESS);
        stats.put("activeRequests", activeRequests);
        stats.put("inProgressRequests", requestRepository.countByStatus(RepairStatus.IN_PROGRESS));
        stats.put("completedRequests", requestRepository.countByStatus(RepairStatus.COMPLETED));
        stats.put("cancelledRequests", requestRepository.countByStatus(RepairStatus.CANCELLED));
        stats.put("rejectedRequests", requestRepository.countByStatus(RepairStatus.REJECTED));
        stats.put("openComplaints", complaintRepository.countByComplaintStatus(ComplaintStatus.OPEN));
        BigDecimal totalPayments = paymentRepository.sumTotalPayments();
        stats.put("totalPayments", totalPayments != null ? totalPayments : BigDecimal.ZERO);
        BigDecimal confirmedPayments = paymentRepository.sumPaymentsByStatus(PaymentStatus.CONFIRMED);
        stats.put("confirmedPayments", confirmedPayments != null ? confirmedPayments : BigDecimal.ZERO);
        return stats;
    }

    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }

    public List<Technician> searchTechnicians(String keyword, VerificationStatus status) {
        String q = keyword != null && !keyword.isBlank() ? keyword.trim().toLowerCase() : null;
        return technicianRepository.findAll().stream()
                .filter(t -> status == null || t.getVerificationStatus() == status)
                .filter(t -> q == null
                        || t.getUser().getFullName().toLowerCase().contains(q)
                        || t.getUser().getEmail().toLowerCase().contains(q)
                        || (t.getWorkshopName() != null && t.getWorkshopName().toLowerCase().contains(q))
                        || (t.getServiceArea() != null && t.getServiceArea().toLowerCase().contains(q)))
                .toList();
    }

    public Technician getTechnicianById(Long technicianId) {
        return technicianRepository.findById(technicianId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician not found"));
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

    public List<RepairRequest> searchRequests(String keyword, RepairStatus status) {
        String q = keyword != null && !keyword.isBlank() ? keyword.trim().toLowerCase() : null;
        return requestRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> status == null || r.getStatus() == status)
                .filter(r -> q == null
                        || String.valueOf(r.getId()).equals(q)
                        || r.getCustomer().getUser().getFullName().toLowerCase().contains(q)
                        || (r.getTechnician() != null && r.getTechnician().getUser().getFullName().toLowerCase().contains(q))
                        || r.getCategory().getCategoryName().toLowerCase().contains(q)
                        || r.getDescription().toLowerCase().contains(q))
                .toList();
    }

    public RepairRequest getRequestById(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Repair request not found"));
    }

    @Transactional
    public void adminCancelRequest(Long requestId, Long adminUserId, String reason) {
        RepairRequest request = getRequestById(requestId);
        if (request.getStatus().isTerminal()) {
            throw new BusinessRuleException("Closed requests cannot be cancelled.");
        }
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        RepairStatus previous = request.getStatus();
        request.setStatus(RepairStatus.CANCELLED);
        requestRepository.save(request);

        String note = (reason != null && !reason.isBlank())
                ? "Cancelled by administrator: " + reason.trim()
                : "Cancelled by administrator";
        historyRepository.save(new RepairStatusHistory(request, previous, RepairStatus.CANCELLED, admin, note));

        notificationService.notifyUser(request.getCustomer().getUser(),
                "Request #" + request.getId() + " Cancelled", note);
        if (request.getTechnician() != null) {
            notificationService.notifyUser(request.getTechnician().getUser(),
                    "Request #" + request.getId() + " Cancelled", note);
        }
    }

    @Transactional
    public void confirmRecordedPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found"));
        payment.setPaymentStatus(PaymentStatus.CONFIRMED);
        paymentRepository.save(payment);
    }

    public List<Map<String, Object>> getCategoryStatistics() {
        Map<Long, Long> reqCounts = new LinkedHashMap<>();
        for (Object[] row : requestRepository.countRequestsByCategory()) {
            reqCounts.put((Long) row[0], (Long) row[1]);
        }
        return categoryRepository.findAllByOrderByCategoryNameAsc().stream()
                .map(c -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("category", c);
                    row.put("requestCount", reqCounts.getOrDefault(c.getId(), 0L));
                    return row;
                })
                .toList();
    }

    public List<Map<String, Object>> getTechnicianPerformance() {
        return technicianRepository.findAll().stream()
                .map(t -> {
                    long completed = requestRepository.countByTechnicianIdAndStatus(t.getId(), RepairStatus.COMPLETED);
                    long totalAssigned = requestRepository.countByTechnicianId(t.getId());
                    Double avg = reviewRepository.findAverageRatingByTechnicianId(t.getId());
                    double rating = avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("technician", t);
                    row.put("completedJobs", completed);
                    row.put("totalAssigned", totalAssigned);
                    row.put("averageRating", rating);
                    return row;
                })
                .sorted(Comparator.comparingLong((Map<String, Object> m) -> (Long) m.get("completedJobs")).reversed())
                .toList();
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
