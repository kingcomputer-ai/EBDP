package com.ebdp.controller;

import com.ebdp.model.RepairRequestStatus;
import com.ebdp.model.ComplaintStatus;
import com.ebdp.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/repair-stats")
@PreAuthorize("hasRole('ADMIN')")
public class RepairAdminStatsController {
    private final RepairRequestRepository requests;
    private final AppointmentRepository appointments;
    private final RepairReviewRepository reviews;
    private final RepairComplaintRepository complaints;
    public RepairAdminStatsController(RepairRequestRepository requests,AppointmentRepository appointments,
            RepairReviewRepository reviews,RepairComplaintRepository complaints){
        this.requests=requests;this.appointments=appointments;this.reviews=reviews;this.complaints=complaints;
    }
    @GetMapping
    public Map<String,Long> stats(){
        Map<String,Long> out=new LinkedHashMap<>();
        out.put("totalRequests",requests.count());
        out.put("pendingRequests",requests.countByStatus(RepairRequestStatus.PENDING));
        out.put("inProgressRequests",requests.countByStatus(RepairRequestStatus.IN_PROGRESS));
        out.put("completedRequests",requests.countByStatus(RepairRequestStatus.COMPLETED));
        out.put("cancelledRequests",requests.countByStatus(RepairRequestStatus.CANCELLED));
        out.put("totalAppointments",appointments.count());
        out.put("totalReviews",reviews.count());
        out.put("openComplaints",complaints.countByStatus(ComplaintStatus.OPEN));
        return out;
    }
}