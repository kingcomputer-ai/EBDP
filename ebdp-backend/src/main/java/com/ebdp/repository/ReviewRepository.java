package com.ebdp.repository;

import com.ebdp.model.Business;
import com.ebdp.model.Review;
import com.ebdp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByBusinessOrderByCreatedAtDesc(Business business);

    List<Review> findByBusinessIdOrderByCreatedAtDesc(Long businessId);

    List<Review> findByCustomerOrderByCreatedAtDesc(User customer);

    Optional<Review> findByBusinessIdAndCustomerId(Long businessId, Long customerId);

    boolean existsByBusinessIdAndCustomerId(Long businessId, Long customerId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.business.id = :businessId")
    Double getAverageRatingForBusiness(@Param("businessId") Long businessId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.business.id = :businessId")
    Integer countByBusinessId(@Param("businessId") Long businessId);
}
