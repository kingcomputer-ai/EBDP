package com.ebdp.controller;

import com.ebdp.model.RepairRequestStatus;
import com.ebdp.model.ComplaintStatus;
import com.ebdp.model.PaymentRecordStatus;
import com.ebdp.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.ebdp.model.RepairRequest;
import com.ebdp.model.RepairPayment;
import java.nio.charset.StandardCharsets;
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
    private final RepairPaymentRepository payments;
    public RepairAdminStatsController(RepairRequestRepository requests,AppointmentRepository appointments,
            RepairReviewRepository reviews,RepairComplaintRepository complaints,RepairPaymentRepository payments){
        this.requests=requests;this.appointments=appointments;this.reviews=reviews;this.complaints=complaints;this.payments=payments;
    }

    @GetMapping(value="/reports/repair-requests.csv", produces="text/csv")
    public ResponseEntity<byte[]> exportRepairRequests() {
        StringBuilder csv = new StringBuilder("Request ID,Customer,Technician,Category,Title,Service Mode,Status,Estimated Cost,Created At\\r\\n");
        for (RepairRequest row : requests.findAll()) {
            csv.append(row.getId()).append(',')
                .append(cell(row.getCustomer().getUsername())).append(',')
                .append(cell(row.getTechnician() == null ? "" : row.getTechnician().getUsername())).append(',')
                .append(cell(row.getCategory())).append(',')
                .append(cell(row.getTitle())).append(',')
                .append(cell(row.getServiceMode().name())).append(',')
                .append(cell(row.getStatus().name())).append(',')
                .append(row.getEstimatedCost() == null ? "" : row.getEstimatedCost().toPlainString()).append(',')
                .append(cell(String.valueOf(row.getCreatedAt()))).append("\\r\\n");
        }
        return csvResponse("repair-requests.csv", csv.toString());
    }

    @GetMapping(value="/reports/payments.csv", produces="text/csv")
    public ResponseEntity<byte[]> exportPayments() {
        StringBuilder csv = new StringBuilder("Payment ID,Repair Request ID,Customer,Amount,Method,Reference,Status,Submitted At,Reviewed At\\r\\n");
        for (RepairPayment row : payments.findAllByOrderBySubmittedAtDesc()) {
            csv.append(row.getId()).append(',')
                .append(row.getRepairRequest().getId()).append(',')
                .append(cell(row.getCustomer().getUsername())).append(',')
                .append(row.getAmount().toPlainString()).append(',')
                .append(cell(row.getMethod().name())).append(',')
                .append(cell(row.getReference())).append(',')
                .append(cell(row.getStatus().name())).append(',')
                .append(cell(String.valueOf(row.getSubmittedAt()))).append(',')
                .append(cell(String.valueOf(row.getReviewedAt()))).append("\\r\\n");
        }
        return csvResponse("repair-payments.csv", csv.toString());
    }

    private String cell(String value) {
        String safe = value == null ? "" : value;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private ResponseEntity<byte[]> csvResponse(String filename, String csv) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv.getBytes(StandardCharsets.UTF_8));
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
        out.put("totalPayments",payments.count());
        out.put("pendingPayments",payments.countByStatus(PaymentRecordStatus.PENDING));
        out.put("confirmedPayments",payments.countByStatus(PaymentRecordStatus.CONFIRMED));
        return out;
    }
}