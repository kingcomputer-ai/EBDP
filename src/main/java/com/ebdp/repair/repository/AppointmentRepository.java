package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByRepairRequestIdOrderByScheduledDatetimeDesc(Long repairRequestId);
    List<Appointment> findByRepairRequestTechnicianIdOrderByScheduledDatetimeAsc(Long technicianId);
    List<Appointment> findByRepairRequestCustomerIdOrderByScheduledDatetimeAsc(Long customerId);
    List<Appointment> findAllByOrderByScheduledDatetimeDesc();
}
