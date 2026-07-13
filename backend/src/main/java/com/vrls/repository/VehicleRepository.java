package com.vrls.repository;

import com.vrls.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    Optional<Vehicle> findByVin(String vin);

    boolean existsByVin(String vin);

    List<Vehicle> findByOwnerId(Long ownerId);

    Page<Vehicle> findByOwnerId(
            Long ownerId,
            Pageable pageable
    );

    List<Vehicle> findByStatus(String status);

    Page<Vehicle> findByStatus(
            String status,
            Pageable pageable
    );

    List<Vehicle> findByVehicleType(String vehicleType);

    Page<Vehicle> findByVehicleType(
            String vehicleType,
            Pageable pageable
    );

    List<Vehicle> findByMake(String make);

    List<Vehicle> findByModel(String model);

    List<Vehicle> findByYear(Integer year);

    List<Vehicle> findByColor(String color);

    List<Vehicle> findByFuelType(String fuelType);

    List<Vehicle> findByTransmission(String transmission);

    List<Vehicle> findByOwnerIdAndStatus(
            Long ownerId,
            String status
    );

    List<Vehicle> findByOwnerIdAndVehicleType(
            Long ownerId,
            String vehicleType
    );
}