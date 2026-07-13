package com.vrls.repository;

import com.vrls.entity.License;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Range;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseRepository extends JpaRepository<License, Long> {

    Optional<License> findByUserId(Long userId);

    List<License> findByExpiryDateBefore(LocalDate currentDate);

    Page<License> findByExpiryDateBefore(
            LocalDate date,
            Pageable pageable
    );

    Optional<License> findByLicenseNumber(String licenseNumber);

    boolean existsByLicenseNumber(String licenseNumber);

    List<License> findByStatus(String status);

    List<License> findByLicenseType(String licenseType);

    List<License> findByExpiryDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<License> findByIssuedById(Long issuedById);

    List<License> findByFeePaid(Boolean feePaid);
}