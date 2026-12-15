package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByRepairRequestIdOrderBySentAtAsc(Long repairRequestId);
}
