package com.vrls.repository;

import com.vrls.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByNationalId(String nationalId);

    Optional<User> findByPhoneNumber(String phoneNumber);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByNationalId(String nationalId);

    boolean existsByPhoneNumber(String phoneNumber);

    List<User> findByIsActive(Boolean isActive);

    List<User> findByIsEmailVerified(Boolean isEmailVerified);

    Page<User> findByIsActive(
            Boolean isActive,
            Pageable pageable
    );

    Page<User> findByIsEmailVerified(
            Boolean isEmailVerified,
            Pageable pageable
    );
}