package com.vrls.repository;

import com.vrls.entity.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findByUserId(Long userId);

    Optional<Registration> findByVehicleId(Long vehicleId);

    Optional<Registration> findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    List<Registration> findByStatus(String status);

    List<Registration> findByIssuedById(Long issuedById);

    List<Registration> findByExpiryDateBefore(LocalDate date);

    List<Registration> findByExpiryDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    Page<Registration> findByUserId(
            Long userId,
            Pageable pageable
    );

    Page<Registration> findByStatus(
            String status,
            Pageable pageable
    );
}