package com.ebdp.repair.repository;

import com.ebdp.repair.entity.User;
import com.ebdp.repair.entity.enums.AccountStatus;
import com.ebdp.repair.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<User> findByPhone(String phone);
    boolean existsByPhone(String phone);
    long countByAccountStatus(AccountStatus accountStatus);
    long countByRoleRoleNameAndAccountStatus(RoleName roleName, AccountStatus accountStatus);
    List<User> findByRoleRoleNameAndAccountStatus(RoleName roleName, AccountStatus accountStatus);
}
