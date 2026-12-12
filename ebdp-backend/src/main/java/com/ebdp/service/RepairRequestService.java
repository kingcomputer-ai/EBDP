package com.ebdp.service;

import com.ebdp.dto.CreateRepairRequest;
import com.ebdp.dto.RepairRequestResponse;
import com.ebdp.model.RepairRequest;
import com.ebdp.model.RepairRequestStatus;
import com.ebdp.model.ServiceMode;
import com.ebdp.model.User;
import com.ebdp.repository.RepairRequestRepository;
import com.ebdp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final UserRepository userRepository;
    private final AppointmentService appointmentService;
    private final PlatformNotificationService notifications;

    public RepairRequestService(RepairRequestRepository repairRequestRepository,
                                UserRepository userRepository, AppointmentService appointmentService, PlatformNotificationService notifications) {
        this.repairRequestRepository = repairRequestRepository;
        this.userRepository = userRepository;
        this.appointmentService = appointmentService;
        this.notifications = notifications;
    }

    public RepairRequestResponse create(Long customerId, CreateRepairRequest input) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer account was not found."));

        if (input.getServiceMode() == ServiceMode.HOME_SERVICE
                && (input.getServiceAddress() == null || input.getServiceAddress().isBlank())) {
            throw new IllegalArgumentException("Service address is required for home service.");
        }
        if (input.getServiceMode() == ServiceMode.WORKSHOP_SERVICE
                && (input.getWorkshopName() == null || input.getWorkshopName().isBlank())) {
            throw new IllegalArgumentException("Workshop name is required for workshop service.");
        }

        RepairRequest request = new RepairRequest();
        request.setCustomer(customer);
        if (input.getTechnicianId() != null) {
            User selected = userRepository.findById(input.getTechnicianId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected technician was not found."));
            if (selected.getRole() != com.ebdp.model.Role.TECHNICIAN || !selected.isEnabled() || !selected.isTechnicianVerified()) {
                throw new IllegalArgumentException("Selected technician is not currently available for booking.");
            }
            request.setTechnician(selected);
        }
        request.setCategory(input.getCategory().trim());
        request.setTitle(input.getTitle().trim());
        request.setDescription(input.getDescription().trim());
        request.setServiceMode(input.getServiceMode());
        request.setServiceAddress(input.getServiceMode() == ServiceMode.HOME_SERVICE
                ? input.getServiceAddress().trim() : null);
        request.setWorkshopName(input.getServiceMode() == ServiceMode.WORKSHOP_SERVICE
                ? input.getWorkshopName().trim() : null);
        request.setPreferredDate(input.getPreferredDate());
        request.setStatus(RepairRequestStatus.PENDING);

        RepairRequest saved = repairRequestRepository.save(request);
        if (saved.getTechnician() != null) {
            notifications.notifyUser(saved.getTechnician().getId(), "Customer selected you", "A customer selected you for repair request: " + saved.getTitle() + ". Please accept or release the request.");
        } else {
            notifications.notifyVerifiedTechnicians("New repair request", "A new repair request is available: " + saved.getTitle());
        }
        return RepairRequestResponse.from(saved);
    }

    public RepairRequestResponse respondToEstimate(Long customerId, Long requestId, boolean accepted) {
        RepairRequest request = repairRequestRepository.findByIdAndCustomer_Id(requestId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.ESTIMATE_SENT) {
            throw new IllegalStateException("There is no estimate awaiting your response.");
        }
        request.setStatus(accepted ? RepairRequestStatus.CUSTOMER_CONFIRMED : RepairRequestStatus.CANCELLED);
        RepairRequest saved = repairRequestRepository.save(request);
        if (accepted) {
            appointmentService.createForConfirmedRepair(saved);
            if (saved.getTechnician() != null) notifications.notifyUser(saved.getTechnician().getId(), "Estimate confirmed", "The customer confirmed the estimate for " + saved.getTitle());
        } else if (saved.getTechnician() != null) {
            notifications.notifyUser(saved.getTechnician().getId(), "Repair request cancelled", "The customer declined the estimate for " + saved.getTitle());
        }
        return RepairRequestResponse.from(saved);
    }


    public RepairRequestResponse cancelByCustomer(Long customerId, Long requestId) {
        RepairRequest request = repairRequestRepository.findByIdAndCustomer_Id(requestId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Repair request was not found."));
        if (request.getStatus() != RepairRequestStatus.PENDING
                && request.getStatus() != RepairRequestStatus.ACCEPTED
                && request.getStatus() != RepairRequestStatus.ESTIMATE_SENT) {
            throw new IllegalStateException("This repair can no longer be cancelled from the customer dashboard.");
        }
        request.setStatus(RepairRequestStatus.CANCELLED);
        RepairRequest saved = repairRequestRepository.save(request);
        if (saved.getTechnician() != null) {
            notifications.notifyUser(saved.getTechnician().getId(), "Repair request cancelled",
                    "The customer cancelled " + saved.getTitle());
        }
        return RepairRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findMine(Long customerId) {
        return repairRequestRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(RepairRequestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findMineById(Long customerId, Long requestId) {
        RepairRequest request = repairRequestRepository.findByIdAndCustomer_Id(requestId, customerId)
                .orElseThrow(() -> new IllegalArgumentException("Repair request was not found."));
        return RepairRequestResponse.from(request);
    }
}
