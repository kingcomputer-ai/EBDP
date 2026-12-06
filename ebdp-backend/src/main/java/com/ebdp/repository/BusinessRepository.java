package com.ebdp.repository;

import com.ebdp.model.Business;
import com.ebdp.model.BusinessStatus;
import com.ebdp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {

    List<Business> findByStatus(BusinessStatus status);

    List<Business> findByStatusAndNameContainingIgnoreCase(BusinessStatus status, String name);

    List<Business> findByStatusAndCategoryId(BusinessStatus status, Long categoryId);

    List<Business> findByOwner(User owner);

    List<Business> findByOwnerId(Long ownerId);

    long countByStatus(BusinessStatus status);

    long countByCategoryId(Long categoryId);

    @Query("SELECT b FROM Business b WHERE b.status = :status AND " +
           "(LOWER(b.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(b.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(b.address) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Business> searchApprovedByKeyword(@Param("status") BusinessStatus status, @Param("query") String query);

    @Query("SELECT b FROM Business b WHERE b.status = :status AND b.category.id = :categoryId AND " +
           "(LOWER(b.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           " LOWER(b.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Business> searchApprovedByCategoryAndKeyword(@Param("status") BusinessStatus status,
                                                     @Param("categoryId") Long categoryId,
                                                     @Param("query") String query);
}
