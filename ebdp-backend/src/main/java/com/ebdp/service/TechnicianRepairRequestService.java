package com.ebdp.service;

import com.ebdp.dto.RepairEstimateRequest;
import com.ebdp.dto.RepairRequestResponse;
import com.ebdp.model.RepairRequest;
import com.ebdp.model.AppointmentStatus;
import com.ebdp.model.RepairRequestStatus;
import com.ebdp.model.Role;
import com.ebdp.model.User;
import com.ebdp.repository.RepairRequestRepository;
import com.ebdp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TechnicianRepairRequestService {
    private final RepairRequestRepository requests;
    private final UserRepository users;
    private final AppointmentService appointmentService;
    private final PlatformNotificationService notifications;

    public TechnicianRepairRequestService(RepairRequestRepository requests, UserRepository users, AppointmentService appointmentService, PlatformNotificationService notifications) {
        this.requests = requests;
        this.users = users;
        this.appointmentService = appointmentService;
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> availableRequests(Long technicianId) {
        activeTechnician(technicianId);
        return requests.findByStatusOrderByCreatedAtDesc(RepairRequestStatus.PENDING)
                .stream().filter(request -> request.getTechnician() == null)
                .map(RepairRequestResponse::publicSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> assignedRequests(Long technicianId) {
        activeTechnician(technicianId);
        return requests.findByTechnicianIdOrderByCreatedAtDesc(technicianId)
                .stream().map(RepairRequestResponse::from).toList();
    }

    public RepairRequestResponse accept(Long technicianId, Long requestId) {
        User technician = activeTechnician(technicianId);
        RepairRequest request = requests.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.PENDING || (request.getTechnician() != null && !request.getTechnician().getId().equals(technicianId))) {
            throw new IllegalStateException("This request is no longer available.");
        }
        request.setTechnician(technician);
        request.setStatus(RepairRequestStatus.ACCEPTED);
        notifications.notifyUser(request.getCustomer().getId(), "Technician accepted request", "A technician accepted your repair request: " + request.getTitle());
        return RepairRequestResponse.from(requests.save(request));
    }

    public RepairRequestResponse reject(Long technicianId, Long requestId) {
        activeTechnician(technicianId);
        RepairRequest request = requests.findByIdAndTechnician_Id(requestId, technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Assigned repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.ACCEPTED && request.getStatus() != RepairRequestStatus.PENDING) {
            throw new IllegalStateException("Only a pending or accepted request can be released.");
        }
        request.setTechnician(null);
        request.setStatus(RepairRequestStatus.PENDING);
        notifications.notifyUser(request.getCustomer().getId(), "Technician released request", "Your repair request is available for another verified technician: " + request.getTitle());
        return RepairRequestResponse.from(requests.save(request));
    }

    public RepairRequestResponse sendEstimate(Long technicianId, Long requestId, RepairEstimateRequest input) {
        activeTechnician(technicianId);
        RepairRequest request = requests.findByIdAndTechnician_Id(requestId, technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Assigned repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.ACCEPTED) {
            throw new IllegalStateException("An estimate can only be sent for an accepted request.");
        }
        request.setEstimatedCost(input.estimatedCost());
        request.setStatus(RepairRequestStatus.ESTIMATE_SENT);
        notifications.notifyUser(request.getCustomer().getId(), "Repair estimate received", "A technician sent an estimate for " + request.getTitle());
        return RepairRequestResponse.from(requests.save(request));
    }

    public RepairRequestResponse startWork(Long technicianId, Long requestId) {
        activeTechnician(technicianId);
        RepairRequest request = requests.findByIdAndTechnician_Id(requestId, technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Assigned repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.CUSTOMER_CONFIRMED) {
            throw new IllegalStateException("Work can start only after the customer confirms the estimate.");
        }
        request.setStatus(RepairRequestStatus.IN_PROGRESS);
        appointmentService.updateStatus(requestId, AppointmentStatus.IN_PROGRESS);
        notifications.notifyUser(request.getCustomer().getId(), "Repair started", "Work has started on " + request.getTitle());
        return RepairRequestResponse.from(requests.save(request));
    }

    public RepairRequestResponse completeWork(Long technicianId, Long requestId) {
        activeTechnician(technicianId);
        RepairRequest request = requests.findByIdAndTechnician_Id(requestId, technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Assigned repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.IN_PROGRESS) {
            throw new IllegalStateException("Only work in progress can be marked completed.");
        }
        request.setStatus(RepairRequestStatus.COMPLETED);
        appointmentService.updateStatus(requestId, AppointmentStatus.COMPLETED);
        notifications.notifyUser(request.getCustomer().getId(), "Repair completed", "The technician marked " + request.getTitle() + " as completed. You can now submit a review.");
        return RepairRequestResponse.from(requests.save(request));
    }

    private User activeTechnician(Long technicianId) {
        User user = users.findById(technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Technician account was not found."));
        if (user.getRole() != Role.TECHNICIAN || !user.isEnabled() || !user.isTechnicianVerified()) {
            throw new IllegalStateException("An active technician account is required.");
        }
        return user;
    }
}
