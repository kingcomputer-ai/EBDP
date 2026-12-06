package com.ebdp.repository;

import com.ebdp.model.Business;
import com.ebdp.model.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {

    List<ServiceItem> findByBusiness(Business business);

    List<ServiceItem> findByBusinessId(Long businessId);
}
