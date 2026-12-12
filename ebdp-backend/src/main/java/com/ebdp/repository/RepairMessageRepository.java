package com.ebdp.repository;

import com.ebdp.model.RepairMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepairMessageRepository extends JpaRepository<RepairMessage, Long> {
    List<RepairMessage> findByRepairRequest_IdOrderByCreatedAtAsc(Long requestId);
}