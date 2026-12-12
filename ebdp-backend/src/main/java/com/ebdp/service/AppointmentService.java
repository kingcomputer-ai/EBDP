package com.ebdp.service;

import com.ebdp.dto.AppointmentResponse;
import com.ebdp.model.*;
import com.ebdp.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AppointmentService {
    private final AppointmentRepository appointments;
    public AppointmentService(AppointmentRepository appointments) { this.appointments = appointments; }

    public List<AppointmentResponse> forCustomer(Long id) {
        return appointments.findByRepairRequest_Customer_IdOrderByCreatedAtDesc(id)
                .stream().map(AppointmentResponse::from).toList();
    }
    public List<AppointmentResponse> forTechnician(Long id) {
        return appointments.findByRepairRequest_Technician_IdOrderByCreatedAtDesc(id)
                .stream().map(AppointmentResponse::from).toList();
    }
    @Transactional
    public void createForConfirmedRepair(RepairRequest request) {
        if (appointments.findByRepairRequest_Id(request.getId()).isPresent()) return;
        Appointment appointment = new Appointment();
        appointment.setRepairRequest(request);
        appointment.setScheduledAt(request.getPreferredDate());
        appointment.setStatus(request.getPreferredDate() == null
                ? AppointmentStatus.REQUESTED : AppointmentStatus.SCHEDULED);
        appointments.save(appointment);
    }
    @Transactional
    public void updateStatus(Long repairRequestId, AppointmentStatus status) {
        appointments.findByRepairRequest_Id(repairRequestId).ifPresent(a -> a.setStatus(status));
    }
}