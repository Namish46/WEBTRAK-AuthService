package com.webtrak.auth.repository;

import com.webtrak.auth.entity.User;
import com.webtrak.auth.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmployeeId(String employeeId);

    boolean existsByEmail(String email);

    boolean existsByEmployeeId(String employeeId);

    List<User> findByStatus(UserStatus status);

    List<User> findByRoles_Name(com.webtrak.auth.entity.RoleType roleType);
}
