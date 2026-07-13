package com.vrls.repository;

import com.vrls.entity.Inspection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InspectionRepository extends JpaRepository<Inspection, Long> {

    List<Inspection> findByVehicleId(Long vehicleId);

    Page<Inspection> findByVehicleId(
            Long vehicleId,
            Pageable pageable
    );

    List<Inspection> findByNextInspectionDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<Inspection> findByUserId(Long userId);

    List<Inspection> findByStatus(String status);

    List<Inspection> findByInspectorId(Long inspectorId);

}