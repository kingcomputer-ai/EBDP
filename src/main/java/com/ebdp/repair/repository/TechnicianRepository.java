package com.ebdp.repair.repository;

import com.ebdp.repair.entity.Technician;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Long> {

    Optional<Technician> findByUserId(Long userId);
    Optional<Technician> findByUserEmailIgnoreCase(String email);

    long countByVerificationStatus(VerificationStatus verificationStatus);
    long countByVerificationStatusAndAvailableTrueAndUserAccountStatus(
            VerificationStatus verificationStatus, AccountStatus accountStatus);

    /**
     * Finds only verified and active technicians, optionally filtered by category and keyword.
     * Enforces BR-03 (unverified/suspended technicians never appear in public search).
     */
    @Query("""
            SELECT DISTINCT t FROM Technician t
            JOIN t.user u
            LEFT JOIN t.specialties ts
            LEFT JOIN ts.category c
            WHERE t.verificationStatus = :verified
              AND t.available = true
              AND u.accountStatus = :active
              AND (:categoryId IS NULL OR ts.category.id = :categoryId)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(t.workshopName, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(t.workshopAddress, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(t.serviceArea, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(t.bio, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(c.categoryName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    List<Technician> searchPublicTechnicians(
            @Param("verified") VerificationStatus verified,
            @Param("active") AccountStatus active,
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword);

    /**
     * Counts publicly bookable (verified, available, active) technicians per category.
     */
    @Query("""
            SELECT ts.category.id, COUNT(DISTINCT t.id)
            FROM Technician t
            JOIN t.user u
            JOIN t.specialties ts
            WHERE t.verificationStatus = :verified
              AND t.available = true
              AND u.accountStatus = :active
            GROUP BY ts.category.id
            """)
    List<Object[]> countPublicTechniciansByCategory(
            @Param("verified") VerificationStatus verified,
            @Param("active") AccountStatus active);
}
