package com.ebdp.service;

import com.ebdp.dto.RepairEstimateRequest;
import com.ebdp.model.*;
import com.ebdp.repository.RepairRequestRepository;
import com.ebdp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TechnicianRepairRequestServiceTest {
    @Mock RepairRequestRepository requests;
    @Mock UserRepository users;
    @Mock AppointmentService appointments;
    @Mock PlatformNotificationService notifications;

    TechnicianRepairRequestService service;
    User technician;
    User customer;
    RepairRequest request;

    @BeforeEach
    void setUp() {
        service = new TechnicianRepairRequestService(requests, users, appointments, notifications);
        technician = new User("repair-tech", "tech@example.test", "hash", Role.TECHNICIAN);
        technician.setId(7L);
        technician.setTechnicianVerified(true);
        customer = new User("repair-customer", "customer@example.test", "hash", Role.CUSTOMER);
        customer.setId(9L);
        request = new RepairRequest();
        request.setCustomer(customer);
        request.setTitle("Laptop repair");
        request.setCategory("Computer / Laptop");
    }

    @Test
    void verifiedTechnicianCanAcceptAvailableRequest() {
        request.setStatus(RepairRequestStatus.PENDING);
        when(users.findById(7L)).thenReturn(Optional.of(technician));
        when(requests.findById(22L)).thenReturn(Optional.of(request));
        when(requests.save(request)).thenReturn(request);

        service.accept(7L, 22L);

        assertEquals(technician, request.getTechnician());
        assertEquals(RepairRequestStatus.ACCEPTED, request.getStatus());
        verify(notifications).notifyUser(eq(9L), anyString(), contains("Laptop repair"));
    }

    @Test
    void unverifiedTechnicianCannotAcceptRequest() {
        technician.setTechnicianVerified(false);
        when(users.findById(7L)).thenReturn(Optional.of(technician));

        assertThrows(IllegalStateException.class, () -> service.accept(7L, 22L));
        verifyNoInteractions(requests);
    }

    @Test
    void technicianCannotStartBeforeCustomerConfirmsEstimate() {
        request.setTechnician(technician);
        request.setStatus(RepairRequestStatus.ESTIMATE_SENT);
        when(users.findById(7L)).thenReturn(Optional.of(technician));
        when(requests.findByIdAndTechnician_Id(22L, 7L)).thenReturn(Optional.of(request));

        assertThrows(IllegalStateException.class, () -> service.startWork(7L, 22L));
        verify(appointments, never()).updateStatus(anyLong(), any());
    }

    @Test
    void technicianCanStartAfterCustomerConfirmation() {
        request.setTechnician(technician);
        request.setStatus(RepairRequestStatus.CUSTOMER_CONFIRMED);
        when(users.findById(7L)).thenReturn(Optional.of(technician));
        when(requests.findByIdAndTechnician_Id(22L, 7L)).thenReturn(Optional.of(request));
        when(requests.save(request)).thenReturn(request);

        service.startWork(7L, 22L);

        assertEquals(RepairRequestStatus.IN_PROGRESS, request.getStatus());
        verify(appointments).updateStatus(22L, AppointmentStatus.IN_PROGRESS);
        verify(notifications).notifyUser(eq(9L), anyString(), contains("Laptop repair"));
    }

    @Test
    void estimateRequiresAcceptedRequest() {
        request.setTechnician(technician);
        request.setStatus(RepairRequestStatus.PENDING);
        when(users.findById(7L)).thenReturn(Optional.of(technician));
        when(requests.findByIdAndTechnician_Id(22L, 7L)).thenReturn(Optional.of(request));

        assertThrows(IllegalStateException.class,
                () -> service.sendEstimate(7L, 22L, new RepairEstimateRequest(new BigDecimal("150.00"))));
    }
}
