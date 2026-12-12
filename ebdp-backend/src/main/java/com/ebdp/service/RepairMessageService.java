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
public class RepairMessageService {
    private final RepairRequestRepository requests;
    private final RepairMessageRepository messages;
    private final UserRepository users;
    public RepairMessageService(RepairRequestRepository requests, RepairMessageRepository messages, UserRepository users) {
        this.requests=requests; this.messages=messages; this.users=users;
    }

    public List<RepairMessageResponse> customerThread(Long customerId, Long requestId) {
        RepairRequest request=requests.findByIdAndCustomer_Id(requestId,customerId)
                .orElseThrow(()->new IllegalArgumentException("Repair request was not found."));
        return thread(request);
    }
    public List<RepairMessageResponse> technicianThread(Long technicianId, Long requestId) {
        RepairRequest request=requests.findByIdAndTechnician_Id(requestId,technicianId)
                .orElseThrow(()->new IllegalArgumentException("Assigned repair request was not found."));
        return thread(request);
    }
    public RepairMessageResponse customerSend(Long customerId, Long requestId, SendRepairMessageRequest input) {
        RepairRequest request=requests.findByIdAndCustomer_Id(requestId,customerId)
                .orElseThrow(()->new IllegalArgumentException("Repair request was not found."));
        if(request.getTechnician()==null) throw new IllegalStateException("A technician must accept the request before messaging.");
        return send(request, users.findById(customerId).orElseThrow(), request.getTechnician(), input.body());
    }
    public RepairMessageResponse technicianSend(Long technicianId, Long requestId, SendRepairMessageRequest input) {
        RepairRequest request=requests.findByIdAndTechnician_Id(requestId,technicianId)
                .orElseThrow(()->new IllegalArgumentException("Assigned repair request was not found."));
        return send(request, users.findById(technicianId).orElseThrow(), request.getCustomer(), input.body());
    }
    private List<RepairMessageResponse> thread(RepairRequest request) {
        List<RepairMessage> rows=messages.findByRepairRequest_IdOrderByCreatedAtAsc(request.getId());
        LocalDateTime now=LocalDateTime.now();
        rows.stream().filter(m->m.getRecipient().getId().equals(request.getCustomer().getId()) || 
                (request.getTechnician()!=null && m.getRecipient().getId().equals(request.getTechnician().getId())))
                .filter(m->m.getReadAt()==null).forEach(m->m.setReadAt(now));
        return rows.stream().map(RepairMessageResponse::from).toList();
    }
    private RepairMessageResponse send(RepairRequest request, User sender, User recipient, String body) {
        RepairMessage m=new RepairMessage(); m.setRepairRequest(request); m.setSender(sender);
        m.setRecipient(recipient); m.setBody(body.trim());
        return RepairMessageResponse.from(messages.save(m));
    }
}