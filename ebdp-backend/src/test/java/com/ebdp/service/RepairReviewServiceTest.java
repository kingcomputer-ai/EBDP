package com.ebdp.service;

import com.ebdp.dto.CreateRepairReviewRequest;
import com.ebdp.model.*;
import com.ebdp.repository.RepairRequestRepository;
import com.ebdp.repository.RepairReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepairReviewServiceTest {
    @Mock RepairRequestRepository requests;
    @Mock RepairReviewRepository reviews;
    RepairReviewService service;
    RepairRequest request;
    User customer;
    User technician;

    @BeforeEach
    void setUp(){
        service=new RepairReviewService(requests,reviews);
        customer=new User("cust","cust@example.test","hash",Role.CUSTOMER);
        customer.setId(1L);
        technician=new User("tech","tech@example.test","hash",Role.TECHNICIAN);
        technician.setId(2L);
        request=new RepairRequest();
        request.setCustomer(customer);
        request.setTechnician(technician);
        request.setTitle("Laptop repair");
        when(requests.findByIdAndCustomer_Id(12L,1L)).thenReturn(Optional.of(request));
    }

    @Test
    void reviewCanBeSubmittedOnlyAfterCompletion(){
        request.setStatus(RepairRequestStatus.IN_PROGRESS);
        assertThrows(IllegalStateException.class,()->service.create(1L,12L,new CreateRepairReviewRequest(5,"Good")));
        verifyNoInteractions(reviews);
    }

    @Test
    void completedRepairCanReceiveOneReview(){
        request.setStatus(RepairRequestStatus.COMPLETED);
        when(reviews.findByRepairRequest_Id(12L)).thenReturn(Optional.empty());
        when(reviews.save(any(RepairReview.class))).thenAnswer(inv->inv.getArgument(0));

        var response=service.create(1L,12L,new CreateRepairReviewRequest(5,"Good service"));

        assertEquals(5,response.rating());
        assertEquals("Good service",response.comment());
        verify(reviews).save(any(RepairReview.class));
    }

    @Test
    void duplicateReviewIsRejected(){
        request.setStatus(RepairRequestStatus.COMPLETED);
        when(reviews.findByRepairRequest_Id(12L)).thenReturn(Optional.of(new RepairReview()));

        assertThrows(IllegalStateException.class,()->service.create(1L,12L,new CreateRepairReviewRequest(4,"Again")));
        verify(reviews,never()).save(any());
    }
}
