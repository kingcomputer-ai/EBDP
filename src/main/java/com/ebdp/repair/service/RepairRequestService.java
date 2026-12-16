package com.ebdp.repair.service;

import com.ebdp.repair.dto.*;
import com.ebdp.repair.entity.*;
import com.ebdp.repair.entity.enums.*;
import com.ebdp.repair.exception.BusinessRuleException;
import com.ebdp.repair.exception.ResourceNotFoundException;
import com.ebdp.repair.exception.UnauthorizedAccessException;
import com.ebdp.repair.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Core service enforcing the repair request lifecycle, ownership,
 * service-mode validation, cost estimates, appointments, messages, and reviews.
 */
@Service
public class RepairRequestService {

    private final RepairRequestRepository requestRepository;
    private final RepairStatusHistoryRepository historyRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final RepairCategoryRepository categoryRepository;
    private final CostEstimateRepository estimateRepository;
    private final AppointmentRepository appointmentRepository;
    private final MessageRepository messageRepository;
    private final ReviewRepository reviewRepository;
    private final ComplaintRepository complaintRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final CommissionService commissionService;
    private final VerificationDocumentService documentService;

    public RepairRequestService(RepairRequestRepository requestRepository,
                                RepairStatusHistoryRepository historyRepository,
                                CustomerRepository customerRepository,
                                TechnicianRepository technicianRepository,
                                RepairCategoryRepository categoryRepository,
                                CostEstimateRepository estimateRepository,
                                AppointmentRepository appointmentRepository,
                                MessageRepository messageRepository,
                                ReviewRepository reviewRepository,
                                ComplaintRepository complaintRepository,
                                PaymentRepository paymentRepository,
                                UserRepository userRepository,
                                NotificationService notificationService,
                                CommissionService commissionService,
                                VerificationDocumentService documentService) {
        this.requestRepository = requestRepository;
        this.historyRepository = historyRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
        this.categoryRepository = categoryRepository;
        this.estimateRepository = estimateRepository;
        this.appointmentRepository = appointmentRepository;
        this.messageRepository = messageRepository;
        this.reviewRepository = reviewRepository;
        this.complaintRepository = complaintRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.commissionService = commissionService;
        this.documentService = documentService;
    }

    /**
     * Submits a new repair request from an authenticated customer.
     * Enforces BR-03, BR-07, BR-08, BR-09.
     */
    @Transactional
    public RepairRequest createRequest(Long customerUserId, RepairRequestCreateDto dto) {
        return createRequest(customerUserId, dto, null);
    }

    @Transactional
    public RepairRequest createRequest(Long customerUserId, RepairRequestCreateDto dto, MultipartFile problemImage) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

        RepairCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Repair category not found"));
        if (!category.isActive()) {
            throw new BusinessRuleException("Selected repair category is currently inactive.");
        }

        Technician chosenTechnician = null;
        if (dto.getTechnicianId() != null) {
            chosenTechnician = technicianRepository.findById(dto.getTechnicianId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected technician not found"));
            if (!chosenTechnician.isEligibleForPublicBooking()) {
                throw new BusinessRuleException("Selected technician is not verified or active.");
            }
        }

        String serviceLocation = null;
        String workshopDetails = null;

        if (dto.getServiceMode() == ServiceMode.HOME_SERVICE) {
            if (dto.getServiceLocation() == null || dto.getServiceLocation().isBlank()) {
                throw new BusinessRuleException("Home Service requires a non-empty service location.");
            }
            serviceLocation = dto.getServiceLocation().trim();
        } else if (dto.getServiceMode() == ServiceMode.WORKSHOP_SERVICE) {
            Long workshopTechId = dto.getSelectedWorkshopTechnicianId() != null
                    ? dto.getSelectedWorkshopTechnicianId()
                    : dto.getTechnicianId();
            if (workshopTechId == null) {
                throw new BusinessRuleException("Workshop Service requires selecting a technician workshop.");
            }
            Technician workshopTech = technicianRepository.findById(workshopTechId)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected workshop technician not found"));
            if (!workshopTech.isEligibleForPublicBooking()) {
                throw new BusinessRuleException("Selected workshop belongs to an unverified or suspended technician.");
            }
            if (!workshopTech.hasValidWorkshop()) {
                throw new BusinessRuleException("Selected technician does not have a valid workshop configured.");
            }
            if (chosenTechnician != null && !chosenTechnician.getId().equals(workshopTech.getId())) {
                throw new BusinessRuleException("Workshop must belong to the selected technician.");
            }
            chosenTechnician = workshopTech;
            workshopDetails = workshopTech.getWorkshopName() + " - " + workshopTech.getWorkshopAddress();
        }

        RepairRequest request = new RepairRequest();
        request.setCustomer(customer);
        request.setTechnician(chosenTechnician);
        request.setCategory(category);
        request.setServiceMode(dto.getServiceMode());
        request.setServiceLocation(serviceLocation);
        request.setWorkshopDetails(workshopDetails);
        request.setProblemTitle(dto.getProblemTitle() != null && !dto.getProblemTitle().isBlank()
                ? dto.getProblemTitle().trim()
                : category.getCategoryName());
        request.setDescription(dto.getDescription().trim());
        if (problemImage != null && !problemImage.isEmpty()) {
            request.setProblemImagePath(documentService.saveRequestProblemImage(problemImage));
        }
        request.setPreferredDatetime(dto.getPreferredDatetime());
        request.setStatus(RepairStatus.PENDING);

        RepairRequest saved = requestRepository.save(request);
        historyRepository.save(new RepairStatusHistory(saved, null, RepairStatus.PENDING,
                customer.getUser(), "Repair request submitted"));

        if (chosenTechnician != null) {
            notificationService.notifyUser(chosenTechnician.getUser(),
                    "New Repair Request #" + saved.getId(),
                    customer.getUser().getFullName() + " submitted a " + category.getCategoryName() + " request.");
        }
        notificationService.notifyUser(customer.getUser(),
                "Repair Request #" + saved.getId() + " Submitted",
                "Your " + category.getCategoryName() + " request has been submitted and is pending review.");
        return saved;
    }

    @Transactional
    public void updatePendingRequest(Long requestId, Long customerUserId, RepairRequestCreateDto dto) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        RepairRequest request = getRequestOrThrow(requestId);
        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedAccessException("You can only modify your own repair requests.");
        }
        if (request.getStatus() != RepairStatus.PENDING) {
            throw new BusinessRuleException("Only PENDING repair requests can be modified.");
        }
        if (dto.getServiceMode() == ServiceMode.HOME_SERVICE) {
            if (dto.getServiceLocation() == null || dto.getServiceLocation().isBlank()) {
                throw new BusinessRuleException("Home Service requires a non-empty service location.");
            }
            request.setServiceMode(ServiceMode.HOME_SERVICE);
            request.setServiceLocation(dto.getServiceLocation().trim());
            request.setWorkshopDetails(null);
        } else if (dto.getServiceMode() == ServiceMode.WORKSHOP_SERVICE) {
            Long workshopTechId = dto.getSelectedWorkshopTechnicianId() != null
                    ? dto.getSelectedWorkshopTechnicianId()
                    : (request.getTechnician() != null ? request.getTechnician().getId() : null);
            if (workshopTechId == null) {
                throw new BusinessRuleException("Workshop Service requires selecting a technician workshop.");
            }
            Technician workshopTech = technicianRepository.findById(workshopTechId)
                    .orElseThrow(() -> new ResourceNotFoundException("Selected workshop technician not found"));
            if (!workshopTech.isEligibleForPublicBooking() || !workshopTech.hasValidWorkshop()) {
                throw new BusinessRuleException("Selected technician does not have an eligible workshop.");
            }
            request.setTechnician(workshopTech);
            request.setServiceMode(ServiceMode.WORKSHOP_SERVICE);
            request.setServiceLocation(null);
            request.setWorkshopDetails(workshopTech.getWorkshopName() + " - " + workshopTech.getWorkshopAddress());
        }
        if (dto.getDescription() != null && !dto.getDescription().isBlank()) {
            request.setDescription(dto.getDescription().trim());
        }
        if (dto.getPreferredDatetime() != null) {
            request.setPreferredDatetime(dto.getPreferredDatetime());
        }
        requestRepository.save(request);
        historyRepository.save(new RepairStatusHistory(request, RepairStatus.PENDING, RepairStatus.PENDING,
                customer.getUser(), "Request details updated by customer"));
    }

    public RepairRequest getAuthorizedRequest(Long requestId, Long currentUserId, RoleName roleName) {
        RepairRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Repair request not found"));

        if (roleName == RoleName.ADMIN) {
            return request;
        }
        if (roleName == RoleName.CUSTOMER) {
            if (!request.getCustomer().getUser().getId().equals(currentUserId)) {
                throw new UnauthorizedAccessException("You can only view your own repair requests.");
            }
            return request;
        }
        if (roleName == RoleName.TECHNICIAN) {
            boolean isAssigned = request.getTechnician() != null
                    && request.getTechnician().getUser().getId().equals(currentUserId);
            boolean isOpenPending = request.getTechnician() == null
                    && request.getStatus() == RepairStatus.PENDING;
            if (!isAssigned && !isOpenPending) {
                throw new UnauthorizedAccessException("You are not authorized to access this repair request.");
            }
            return request;
        }
        throw new UnauthorizedAccessException("Unauthorized access.");
    }

    /**
     * Technician accepts a PENDING request (either assigned to them or open).
     */
    @Transactional
    public void acceptRequest(Long requestId, Long technicianUserId) {
        Technician tech = getEligibleTechnician(technicianUserId);
        RepairRequest request = getRequestOrThrow(requestId);

        if (request.getTechnician() != null && !request.getTechnician().getId().equals(tech.getId())) {
            throw new UnauthorizedAccessException("This request is assigned to another technician.");
        }
        transitionStatus(request, RepairStatus.ACCEPTED, tech.getUser(), "Accepted by technician");
        request.setTechnician(tech);
        requestRepository.save(request);

        // Automatically create initial scheduled appointment matching preferred date/time
        Appointment appointment = new Appointment();
        appointment.setRepairRequest(request);
        appointment.setScheduledDatetime(request.getPreferredDatetime());
        appointment.setAppointmentStatus(AppointmentStatus.SCHEDULED);
        appointment.setNotes("Initial appointment based on customer preferred time.");
        appointmentRepository.save(appointment);

        notificationService.notifyUser(request.getCustomer().getUser(),
                "Request #" + request.getId() + " Accepted",
                tech.getUser().getFullName() + " accepted your repair request and will send a cost estimate.");
    }

    @Transactional
    public void rejectRequest(Long requestId, Long technicianUserId, String reason) {
        Technician tech = getEligibleTechnician(technicianUserId);
        RepairRequest request = getAssignedRequestForTech(requestId, tech.getId());

        transitionStatus(request, RepairStatus.REJECTED, tech.getUser(),
                (reason != null && !reason.isBlank()) ? reason : "Rejected by technician");
        requestRepository.save(request);

        notificationService.notifyUser(request.getCustomer().getUser(),
                "Request #" + request.getId() + " Rejected",
                "Your repair request was rejected by the technician.");
    }

    @Transactional
    public void cancelRequestByCustomer(Long requestId, Long customerUserId, String reason) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        RepairRequest request = getRequestOrThrow(requestId);

        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedAccessException("You can only cancel your own repair requests.");
        }
        if (request.getStatus() == RepairStatus.IN_PROGRESS || request.getStatus().isTerminal()) {
            throw new BusinessRuleException("Cannot cancel a request in status: " + request.getStatus());
        }
        transitionStatus(request, RepairStatus.CANCELLED, customer.getUser(),
                (reason != null && !reason.isBlank()) ? reason : "Cancelled by customer");
        requestRepository.save(request);

        if (request.getTechnician() != null) {
            notificationService.notifyUser(request.getTechnician().getUser(),
                    "Request #" + request.getId() + " Cancelled",
                    "The customer cancelled repair request #" + request.getId() + ".");
        }
    }

    /**
     * Assigned technician prepares and sends a cost estimate (BR-04: must be ACCEPTED first).
     */
    @Transactional
    public CostEstimate sendEstimate(Long requestId, Long technicianUserId, CostEstimateDto dto) {
        Technician tech = getEligibleTechnician(technicianUserId);
        RepairRequest request = getAssignedRequestForTech(requestId, tech.getId());

        if (request.getStatus() != RepairStatus.ACCEPTED) {
            throw new BusinessRuleException("A cost estimate can only be sent after the request is ACCEPTED.");
        }

        CostEstimate estimate = new CostEstimate();
        estimate.setRepairRequest(request);
        estimate.setTechnician(tech);
        estimate.setLaborCost(dto.getLaborCost());
        estimate.setPartsCost(dto.getPartsCost());
        estimate.setTravelFee(dto.getTravelFee() != null ? dto.getTravelFee() : BigDecimal.ZERO);
        estimate.setOtherCharges(dto.getOtherCharges() != null ? dto.getOtherCharges() : BigDecimal.ZERO);
        estimate.calculateTotal(); // Always calculated in service layer
        if (dto.getEstimatedCompletionTime() != null && !dto.getEstimatedCompletionTime().isBlank()) {
            estimate.setEstimatedCompletionTime(dto.getEstimatedCompletionTime().trim());
        }
        estimate.setDescription(dto.getDescription().trim());
        estimate.setCustomerDecision(EstimateDecision.PENDING);
        CostEstimate savedEstimate = estimateRepository.save(estimate);

        transitionStatus(request, RepairStatus.ESTIMATE_SENT, tech.getUser(),
                "Estimate sent: ETB " + savedEstimate.getTotalCost());
        requestRepository.save(request);

        notificationService.notifyUser(request.getCustomer().getUser(),
                "Cost Estimate Ready for Request #" + request.getId(),
                "Total estimated cost: ETB " + savedEstimate.getTotalCost() + ". Please review and confirm.");

        return savedEstimate;
    }

    /**
     * Owning customer accepts or declines a sent estimate.
     */
    @Transactional
    public void decideEstimate(Long requestId, Long customerUserId, boolean accept) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        RepairRequest request = getRequestOrThrow(requestId);

        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedAccessException("Only the owning customer can decide on an estimate.");
        }
        if (request.getStatus() != RepairStatus.ESTIMATE_SENT) {
            throw new BusinessRuleException("No pending estimate decision is allowed in status: " + request.getStatus());
        }

        CostEstimate estimate = estimateRepository.findTopByRepairRequestIdOrderBySentAtDesc(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Cost estimate not found"));

        estimate.setDecidedAt(LocalDateTime.now());
        if (accept) {
            estimate.setCustomerDecision(EstimateDecision.ACCEPTED);
            estimateRepository.save(estimate);
            transitionStatus(request, RepairStatus.CUSTOMER_CONFIRMED, customer.getUser(), "Customer confirmed estimate");
            requestRepository.save(request);

            if (request.getTechnician() != null) {
                notificationService.notifyUser(request.getTechnician().getUser(),
                        "Estimate Confirmed (#" + request.getId() + ")",
                        "Customer confirmed the estimate. You may now start the repair.");
            }
        } else {
            estimate.setCustomerDecision(EstimateDecision.DECLINED);
            estimateRepository.save(estimate);
            transitionStatus(request, RepairStatus.CANCELLED, customer.getUser(), "Customer declined estimate");
            requestRepository.save(request);

            if (request.getTechnician() != null) {
                notificationService.notifyUser(request.getTechnician().getUser(),
                        "Estimate Declined (#" + request.getId() + ")",
                        "Customer declined the estimate and cancelled request #" + request.getId() + ".");
            }
        }
    }

    /**
     * Customer requests a revised cost estimate instead of cancelling the request.
     */
    @Transactional
    public void requestEstimateRevision(Long requestId, Long customerUserId, String reason) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        RepairRequest request = getRequestOrThrow(requestId);
        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedAccessException("Only the owning customer can request an estimate revision.");
        }
        if (request.getStatus() != RepairStatus.ESTIMATE_SENT) {
            throw new BusinessRuleException("Estimate revision can only be requested while an estimate is pending.");
        }
        CostEstimate estimate = estimateRepository.findTopByRepairRequestIdOrderBySentAtDesc(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Cost estimate not found"));
        estimate.setCustomerDecision(EstimateDecision.DECLINED);
        estimate.setDecidedAt(LocalDateTime.now());
        estimateRepository.save(estimate);

        String note = (reason != null && !reason.isBlank())
                ? "Customer requested estimate revision: " + reason.trim()
                : "Customer requested estimate revision";
        transitionStatus(request, RepairStatus.ACCEPTED, customer.getUser(), note);
        requestRepository.save(request);

        if (request.getTechnician() != null) {
            notificationService.notifyUser(request.getTechnician().getUser(),
                    "Estimate Revision Requested (#" + request.getId() + ")",
                    note);
        }
    }

    /**
     * Assigned technician starts repair work.
     * BR-05: Cannot move to IN_PROGRESS until customer has confirmed the estimate.
     */
    @Transactional
    public void startRepair(Long requestId, Long technicianUserId) {
        Technician tech = getEligibleTechnician(technicianUserId);
        RepairRequest request = getAssignedRequestForTech(requestId, tech.getId());

        CostEstimate latestEstimate = estimateRepository.findTopByRepairRequestIdOrderBySentAtDesc(requestId)
                .orElseThrow(() -> new BusinessRuleException("Cannot start repair without a confirmed cost estimate."));
        if (latestEstimate.getCustomerDecision() != EstimateDecision.ACCEPTED) {
            throw new BusinessRuleException("Repair cannot enter IN_PROGRESS until the customer confirms the estimate.");
        }

        transitionStatus(request, RepairStatus.IN_PROGRESS, tech.getUser(), "Repair work started");
        requestRepository.save(request);

        notificationService.notifyUser(request.getCustomer().getUser(),
                "Repair Started (#" + request.getId() + ")",
                tech.getUser().getFullName() + " has started working on your repair.");
    }

    @Transactional
    public void completeRepair(Long requestId, Long technicianUserId) {
        Technician tech = getEligibleTechnician(technicianUserId);
        RepairRequest request = getAssignedRequestForTech(requestId, tech.getId());

        transitionStatus(request, RepairStatus.COMPLETED, tech.getUser(), "Repair work completed");
        RepairRequest saved = requestRepository.save(request);
        commissionService.recordCommissionForCompletedRepair(saved);

        notificationService.notifyUser(request.getCustomer().getUser(),
                "Repair Completed (#" + request.getId() + ")",
                "Your repair is complete! You can now leave a rating and review.");
    }

    @Transactional
    public Appointment scheduleAppointment(Long requestId, Long technicianUserId, LocalDateTime datetime, String notes) {
        Technician tech = getEligibleTechnician(technicianUserId);
        RepairRequest request = getAssignedRequestForTech(requestId, tech.getId());
        if (request.getStatus().isTerminal()) {
            throw new BusinessRuleException("Cannot schedule appointments for a closed request.");
        }
        Appointment appointment = new Appointment();
        appointment.setRepairRequest(request);
        appointment.setScheduledDatetime(datetime);
        appointment.setAppointmentStatus(AppointmentStatus.CONFIRMED);
        appointment.setNotes(notes);
        Appointment saved = appointmentRepository.save(appointment);
        notificationService.notifyUser(request.getCustomer().getUser(),
                "Appointment Scheduled (#" + request.getId() + ")",
                "Your repair appointment is scheduled for " + datetime + ".");
        return saved;
    }

    @Transactional
    public void updateAppointmentStatus(Long appointmentId, Long technicianUserId, AppointmentStatus status) {
        Technician tech = getEligibleTechnician(technicianUserId);
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        if (appointment.getRepairRequest().getTechnician() == null
                || !appointment.getRepairRequest().getTechnician().getId().equals(tech.getId())) {
            throw new UnauthorizedAccessException("You can only manage appointments for your own requests.");
        }
        appointment.setAppointmentStatus(status);
        appointmentRepository.save(appointment);
        notificationService.notifyUser(appointment.getRepairRequest().getCustomer().getUser(),
                "Appointment Updated (#" + appointment.getRepairRequest().getId() + ")",
                "Appointment status changed to " + status + ".");
    }

    @Transactional
    public Message sendMessage(Long requestId, Long senderUserId, String text) {
        if (text == null || text.isBlank()) {
            throw new BusinessRuleException("Message text cannot be empty.");
        }
        User sender = userRepository.findById(senderUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RepairRequest request = getRequestOrThrow(requestId);

        User customerUser = request.getCustomer().getUser();
        User techUser = request.getTechnician() != null ? request.getTechnician().getUser() : null;

        User receiver;
        if (sender.getId().equals(customerUser.getId())) {
            if (techUser == null) {
                throw new BusinessRuleException("Cannot send a message until a technician is assigned.");
            }
            receiver = techUser;
        } else if (techUser != null && sender.getId().equals(techUser.getId())) {
            receiver = customerUser;
        } else {
            throw new UnauthorizedAccessException("Only authorized participants can message on this repair request.");
        }

        Message msg = new Message();
        msg.setRepairRequest(request);
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setMessageText(text.trim());
        Message saved = messageRepository.save(msg);

        notificationService.notifyUser(receiver,
                "New Message on Request #" + requestId,
                sender.getFullName() + ": " + text.trim());
        return saved;
    }

    /**
     * BR-06: Review allowed only for COMPLETED repair requests, and max 1 review per request.
     */
    @Transactional
    public Review submitReview(Long requestId, Long customerUserId, ReviewDto dto) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        RepairRequest request = getRequestOrThrow(requestId);

        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedAccessException("You can only review your own repair requests.");
        }
        if (request.getStatus() != RepairStatus.COMPLETED) {
            throw new BusinessRuleException("Reviews can only be submitted after a repair is COMPLETED.");
        }
        if (reviewRepository.existsByRepairRequestId(requestId)) {
            throw new BusinessRuleException("A review has already been submitted for this repair request.");
        }
        if (request.getTechnician() == null) {
            throw new BusinessRuleException("No technician is associated with this request.");
        }

        Review review = new Review();
        review.setRepairRequest(request);
        review.setCustomer(customer);
        review.setTechnician(request.getTechnician());
        review.setRating(dto.getRating());
        review.setComment(dto.getComment().trim());
        review.setModerationStatus(ModerationStatus.VISIBLE);
        return reviewRepository.save(review);
    }

    @Transactional
    public Complaint submitComplaint(Long customerUserId, ComplaintDto dto) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Complaint complaint = new Complaint();
        complaint.setCustomer(customer);
        if (dto.getRepairRequestId() != null) {
            RepairRequest request = getRequestOrThrow(dto.getRepairRequestId());
            if (!request.getCustomer().getId().equals(customer.getId())) {
                throw new UnauthorizedAccessException("You can only file complaints for your own requests.");
            }
            complaint.setRepairRequest(request);
        }
        complaint.setSubject(dto.getSubject().trim());
        complaint.setDescription(dto.getDescription().trim());
        complaint.setComplaintStatus(ComplaintStatus.OPEN);
        Complaint saved = complaintRepository.save(complaint);
        userRepository.findByRoleRoleNameAndAccountStatus(RoleName.ADMIN, AccountStatus.ACTIVE)
                .forEach(admin -> notificationService.notifyUser(admin,
                        "New Customer Complaint #" + saved.getId(),
                        customer.getUser().getFullName() + ": " + saved.getSubject()));
        return saved;
    }

    @Transactional
    public Payment recordPayment(Long requestId, Long customerUserId, PaymentDto dto) {
        Customer customer = customerRepository.findByUserId(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        RepairRequest request = getRequestOrThrow(requestId);
        if (!request.getCustomer().getId().equals(customer.getId())) {
            throw new UnauthorizedAccessException("You can only record payments for your own requests.");
        }
        if (request.getStatus() != RepairStatus.COMPLETED && request.getStatus() != RepairStatus.IN_PROGRESS
                && request.getStatus() != RepairStatus.CUSTOMER_CONFIRMED) {
            throw new BusinessRuleException("Payment can only be recorded after estimate confirmation.");
        }

        Payment payment = new Payment();
        payment.setRepairRequest(request);
        payment.setAmount(dto.getAmount());
        payment.setPaymentMethod(dto.getPaymentMethod().trim());
        payment.setTransactionReference(dto.getTransactionReference());
        payment.setPaymentStatus(PaymentStatus.RECORDED);
        return paymentRepository.save(payment);
    }

    // --- Helper methods ---

    private void transitionStatus(RepairRequest request, RepairStatus nextStatus, User actor, String note) {
        RepairStatus current = request.getStatus();
        if (!current.canTransitionTo(nextStatus)) {
            throw new BusinessRuleException(
                    "Invalid status transition from " + current + " to " + nextStatus + ".");
        }
        request.setStatus(nextStatus);
        historyRepository.save(new RepairStatusHistory(request, current, nextStatus, actor, note));
    }

    private RepairRequest getRequestOrThrow(Long requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Repair request #" + requestId + " not found."));
    }

    private Technician getEligibleTechnician(Long technicianUserId) {
        Technician tech = technicianRepository.findByUserId(technicianUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Technician profile not found."));
        if (!tech.isEligibleForPublicBooking()) {
            throw new BusinessRuleException("Only verified and active technicians can perform this action.");
        }
        return tech;
    }

    private RepairRequest getAssignedRequestForTech(Long requestId, Long technicianId) {
        RepairRequest request = getRequestOrThrow(requestId);
        if (request.getTechnician() == null || !request.getTechnician().getId().equals(technicianId)) {
            throw new UnauthorizedAccessException("This repair request is not assigned to you.");
        }
        return request;
    }

    public List<RepairRequest> getCustomerRequests(Long customerId) {
        return requestRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<RepairRequest> getTechnicianAssignedRequests(Long technicianId) {
        return requestRepository.findByTechnicianIdOrderByCreatedAtDesc(technicianId);
    }

    public List<RepairRequest> getOpenPendingRequests() {
        return requestRepository.findByTechnicianIsNullAndStatusOrderByCreatedAtDesc(RepairStatus.PENDING);
    }

    public List<RepairStatusHistory> getHistory(Long requestId) {
        return historyRepository.findByRepairRequestIdOrderByChangedAtAsc(requestId);
    }

    public List<CostEstimate> getEstimates(Long requestId) {
        return estimateRepository.findByRepairRequestIdOrderBySentAtDesc(requestId);
    }

    public List<Appointment> getAppointmentsForRequest(Long requestId) {
        return appointmentRepository.findByRepairRequestIdOrderByScheduledDatetimeDesc(requestId);
    }

    public List<Appointment> getTechnicianAppointments(Long technicianId) {
        return appointmentRepository.findByRepairRequestTechnicianIdOrderByScheduledDatetimeAsc(technicianId);
    }

    public List<Appointment> getCustomerAppointments(Long customerId) {
        return appointmentRepository.findByRepairRequestCustomerIdOrderByScheduledDatetimeAsc(customerId);
    }

    public List<Message> getMessages(Long requestId) {
        return messageRepository.findByRepairRequestIdOrderBySentAtAsc(requestId);
    }

    public List<Payment> getPayments(Long requestId) {
        return paymentRepository.findByRepairRequestIdOrderByPaidAtDesc(requestId);
    }

    public List<Complaint> getCustomerComplaints(Long customerId) {
        return complaintRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}
