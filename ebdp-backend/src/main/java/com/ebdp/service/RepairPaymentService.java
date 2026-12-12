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
        if(request.getEstimatedCost()==null || (request.getStatus()!=RepairRequestStatus.CUSTOMER_CONFIRMED
                && request.getStatus()!=RepairRequestStatus.IN_PROGRESS
                && request.getStatus()!=RepairRequestStatus.COMPLETED)){
            throw new IllegalStateException("The customer must confirm the estimate before recording a payment.");
        }
        java.math.BigDecimal recordedTotal=payments.findByRepairRequest_Id(requestId).stream()
                .filter(p->p.getStatus()!=PaymentRecordStatus.REJECTED)
                .map(RepairPayment::getAmount).reduce(java.math.BigDecimal.ZERO,java.math.BigDecimal::add);
        if(recordedTotal.add(input.amount()).compareTo(request.getEstimatedCost())>0)
            throw new IllegalArgumentException("Total payment records cannot exceed the repair estimate.");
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