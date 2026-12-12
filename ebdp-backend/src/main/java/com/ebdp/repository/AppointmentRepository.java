package com.ebdp.repository;

import com.ebdp.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByRepairRequest_Customer_IdOrderByCreatedAtDesc(Long customerId);
    List<Appointment> findByRepairRequest_Technician_IdOrderByCreatedAtDesc(Long technicianId);
    Optional<Appointment> findByRepairRequest_Id(Long repairRequestId);
}