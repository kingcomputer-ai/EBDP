package com.ebdp.repair.repository;

import com.ebdp.repair.entity.User;
import com.ebdp.repair.entity.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByAccountStatus(AccountStatus accountStatus);
}
