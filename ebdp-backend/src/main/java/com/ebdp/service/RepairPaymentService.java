package com.ebdp.service;

import com.ebdp.dto.*;
import com.ebdp.model.*;
import com.ebdp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RepairPaymentService {
    private final RepairRequestRepository requests;
    private final RepairPaymentRepository payments;
    public RepairPaymentService(RepairRequestRepository requests,RepairPaymentRepository payments){
        this.requests=requests;this.payments=payments;
    }
    public RepairPaymentResponse create(Long customerId,Long requestId,CreateRepairPaymentRequest input){
        RepairRequest request=requests.findByIdAndCustomer_Id(requestId,customerId)
                .orElseThrow(()->new IllegalArgumentException("Repair request was not found."));
        if(request.getEstimatedCost()==null || request.getStatus()==RepairRequestStatus.CANCELLED
                || request.getStatus()==RepairRequestStatus.REJECTED){
            throw new IllegalStateException("A valid estimate is required before recording a payment.");
        }
        if(input.amount().compareTo(request.getEstimatedCost())>0)
            throw new IllegalArgumentException("Payment amount cannot exceed the repair estimate.");
        RepairPayment payment=new RepairPayment();payment.setRepairRequest(request);
        payment.setCustomer(request.getCustomer());payment.setAmount(input.amount());
        payment.setMethod(input.method());payment.setReference(input.reference());
        return RepairPaymentResponse.from(payments.save(payment));
    }
    @Transactional(readOnly=true)
    public List<RepairPaymentResponse> mine(Long customerId){
        return payments.findByCustomer_IdOrderBySubmittedAtDesc(customerId).stream().map(RepairPaymentResponse::from).toList();
    }
    @Transactional(readOnly=true)
    public List<RepairPaymentResponse> all(){
        return payments.findAllByOrderBySubmittedAtDesc().stream().map(RepairPaymentResponse::from).toList();
    }
    public RepairPaymentResponse review(Long id,UpdateRepairPaymentRequest input){
        RepairPayment payment=payments.findById(id).orElseThrow(()->new IllegalArgumentException("Payment record was not found."));
        if(input.status()==PaymentRecordStatus.PENDING)
            throw new IllegalArgumentException("Admin review must confirm or reject a payment record.");
        payment.setStatus(input.status());payment.setReviewedAt(LocalDateTime.now());
        return RepairPaymentResponse.from(payment);
    }
}