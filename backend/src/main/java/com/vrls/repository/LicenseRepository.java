package com.vrls.repository;

import com.vrls.entity.License;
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

    @Query("SELECT l FROM License l WHERE l.expiryDate < :currentDate")
    List<License> findExpiredLicenses(@Param("currentDate") LocalDate currentDate);
}