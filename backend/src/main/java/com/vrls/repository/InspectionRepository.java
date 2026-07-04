package com.vrls.repository;

import com.vrls.entity.Inspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InspectionRepository extends JpaRepository<Inspection, Long> {

    List<Inspection> findByVehicleId(Long vehicleId);

    @Query("SELECT i FROM Inspection i WHERE i.nextInspectionDate BETWEEN :startDate AND :endDate")
    List<Inspection> findUpcomingInspections(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}