package com.ebdp.service;

import com.ebdp.dto.CreateRepairPaymentRequest;
import com.ebdp.model.*;
import com.ebdp.repository.RepairPaymentRepository;
import com.ebdp.repository.RepairRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepairPaymentServiceTest {
    @Mock RepairRequestRepository requests;
    @Mock RepairPaymentRepository payments;
    RepairPaymentService service;
    RepairRequest request;
    User customer;

    @BeforeEach
    void setUp() {
        service = new RepairPaymentService(requests, payments);
        customer = new User("customer1", "customer@example.test", "hash", Role.CUSTOMER);
        customer.setId(1L);
        request = new RepairRequest();
        request.setCustomer(customer);
        request.setTitle("Phone repair");
        request.setEstimatedCost(new BigDecimal("500.00"));
        request.setStatus(RepairRequestStatus.ESTIMATE_SENT);
        when(requests.findByIdAndCustomer_Id(10L, 1L)).thenReturn(Optional.of(request));
    }

    @Test
    void paymentCannotBeRecordedBeforeEstimateIsConfirmed() {
        assertThrows(IllegalStateException.class, () -> service.create(1L, 10L,
                new CreateRepairPaymentRequest(new BigDecimal("100.00"), PaymentMethod.CASH, null)));
        verifyNoInteractions(payments);
    }

    @Test
    void paymentCannotExceedEstimate() {
        request.setStatus(RepairRequestStatus.CUSTOMER_CONFIRMED);
        when(payments.findByRepairRequest_Id(10L)).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> service.create(1L, 10L,
                new CreateRepairPaymentRequest(new BigDecimal("501.00"), PaymentMethod.CASH, null)));
        verify(payments).findByRepairRequest_Id(10L);
        verify(payments, never()).save(any());
    }

    @Test
    void multiplePaymentRecordsCannotExceedEstimate() {
        request.setStatus(RepairRequestStatus.IN_PROGRESS);
        RepairPayment previous = new RepairPayment();
        previous.setAmount(new BigDecimal("400.00"));
        previous.setStatus(PaymentRecordStatus.PENDING);
        when(payments.findByRepairRequest_Id(10L)).thenReturn(List.of(previous));
        assertThrows(IllegalArgumentException.class, () -> service.create(1L, 10L,
                new CreateRepairPaymentRequest(new BigDecimal("101.00"), PaymentMethod.TELEBIRR, "ref-1")));
        verify(payments, never()).save(any());
    }
}
