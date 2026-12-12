package com.ebdp.service;

import com.ebdp.dto.*;
import com.ebdp.model.*;
import com.ebdp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RepairComplaintService {
    private final RepairRequestRepository requests;
    private final RepairComplaintRepository complaints;
    public RepairComplaintService(RepairRequestRepository requests, RepairComplaintRepository complaints) {
        this.requests=requests; this.complaints=complaints;
    }
    public RepairComplaintResponse create(Long customerId, Long requestId, CreateRepairComplaintRequest input) {
        RepairRequest request=requests.findByIdAndCustomer_Id(requestId,customerId)
                .orElseThrow(()->new IllegalArgumentException("Repair request was not found."));
        RepairComplaint c=new RepairComplaint(); c.setRepairRequest(request); c.setCustomer(request.getCustomer());
        c.setDescription(input.description().trim());
        return RepairComplaintResponse.from(complaints.save(c));
    }
    @Transactional(readOnly=true)
    public List<RepairComplaintResponse> mine(Long customerId) {
        return complaints.findByCustomer_IdOrderByCreatedAtDesc(customerId).stream().map(RepairComplaintResponse::from).toList();
    }
    @Transactional(readOnly=true)
    public List<RepairComplaintResponse> all() {
        return complaints.findAllByOrderByCreatedAtDesc().stream().map(RepairComplaintResponse::from).toList();
    }
    public RepairComplaintResponse update(Long id, UpdateComplaintRequest input) {
        RepairComplaint c=complaints.findById(id).orElseThrow(()->new IllegalArgumentException("Complaint was not found."));
        c.setStatus(input.status()); c.setAdminNote(input.adminNote());
        return RepairComplaintResponse.from(c);
    }
}