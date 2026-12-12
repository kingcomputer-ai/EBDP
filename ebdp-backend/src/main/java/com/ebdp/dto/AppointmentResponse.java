package com.ebdp.dto;

import com.ebdp.model.Appointment;
import com.ebdp.model.AppointmentStatus;
import com.ebdp.model.ServiceMode;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id, Long repairRequestId, String title, String category,
        ServiceMode serviceMode, LocalDateTime scheduledAt, AppointmentStatus status
) {
    public static AppointmentResponse from(Appointment appointment) {
        var request = appointment.getRepairRequest();
        return new AppointmentResponse(appointment.getId(), request.getId(), request.getTitle(),
                request.getCategory(), request.getServiceMode(), appointment.getScheduledAt(),
                appointment.getStatus());
    }
}