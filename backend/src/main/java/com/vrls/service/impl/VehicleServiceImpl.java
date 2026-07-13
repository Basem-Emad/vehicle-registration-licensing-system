package com.vrls.service.impl;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.DuplicateResourceException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.NotificationService;
import com.vrls.service.UserService;
import com.vrls.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserService userService;
    private final NotificationService notificationService;


    @Override
    @Transactional
    public VehicleResponseDTO registerVehicle(VehicleRequestDTO dto) {
        log.info("Initiating vehicle registration for VIN: {}", dto.getVin());

        if (vehicleRepository.existsByVin(dto.getVin())) {
            throw new DuplicateResourceException("Vehicle with VIN " + dto.getVin() + " already exists");
        }

        User currentUser = userService.getCurrentUser();

        Vehicle vehicle = Vehicle.builder()
                .vin(dto.getVin())
                .make(dto.getMake())
                .model(dto.getModel())
                .year(dto.getYear())
                .color(dto.getColor())
                .fuelType(dto.getFuelType())
                .transmission(dto.getTransmission())
                .engineCapacity(dto.getEngineCapacity())
                .chassisNumber(dto.getChassisNumber())
                .vehicleType(dto.getVehicleType())
                .status("PENDING_APPROVAL")
                .owner(currentUser)
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        notificationService.createNotification(
                currentUser.getId(),
                "Vehicle Registration",
                "Your vehicle (" + savedVehicle.getVin() + ") has been registered successfully and is pending approval.",
                "SUCCESS"
        );

        return mapToResponseDTO(savedVehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleResponseDTO getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));
        return mapToResponseDTO(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> getCurrentUserVehicles() {
        User currentUser = userService.getCurrentUser();
        return vehicleRepository.findByOwnerId(currentUser.getId()).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public VehicleResponseDTO updateVehicle(Long id, VehicleRequestDTO dto) {

        User currentUser = userService.getCurrentUser();

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicle not found with id: " + id));

        if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException(
                    "You are not allowed to update this vehicle");
        }

        if (!vehicle.getVin().equals(dto.getVin())
                && vehicleRepository.existsByVin(dto.getVin())) {

            throw new DuplicateResourceException(
                    "Vehicle with VIN " + dto.getVin() + " already exists");
        }

        vehicle.setVin(dto.getVin());
        vehicle.setMake(dto.getMake());
        vehicle.setModel(dto.getModel());
        vehicle.setYear(dto.getYear());
        vehicle.setColor(dto.getColor());
        vehicle.setFuelType(dto.getFuelType());
        vehicle.setTransmission(dto.getTransmission());
        vehicle.setEngineCapacity(dto.getEngineCapacity());
        vehicle.setChassisNumber(dto.getChassisNumber());
        vehicle.setVehicleType(dto.getVehicleType());
        vehicle.setStatus("PENDING_APPROVAL");

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        notificationService.createNotification(
                currentUser.getId(),
                "Vehicle Updated",
                "Your vehicle (" + savedVehicle.getVin() + ") has been updated successfully.",
                "INFO"
        );

        return mapToResponseDTO(savedVehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id) {

        User currentUser = userService.getCurrentUser();

        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicle not found with id: " + id));

        if (!vehicle.getOwner().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException(
                    "You are not allowed to delete this vehicle");
        }

        vehicleRepository.delete(vehicle);

        notificationService.createNotification(
                currentUser.getId(),
                "Vehicle Deleted",
                "Your vehicle (" + vehicle.getVin() + ") has been deleted successfully.",
                "WARNING"
        );
    }

    @Override
    @Transactional
    public VehicleResponseDTO updateVehicleStatus(Long id, String status) {
        log.info("Updating status for vehicle ID: {} to {}", id, status);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        List<String> allowedStatus = List.of(
                "APPROVED",
                "REJECTED",
                "PENDING_APPROVAL"
        );

        if (!allowedStatus.contains(status.toUpperCase())) {
            throw new IllegalArgumentException("Invalid vehicle status");
        }

        vehicle.setStatus(status);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        String title;
        String message;
        String type;

        switch (status.toUpperCase()) {

            case "APPROVED" -> {
                title = "Vehicle Approved";
                message = "Congratulations! Your vehicle (" +
                        savedVehicle.getVin() +
                        ") has been approved.";
                type = "SUCCESS";
            }

            case "REJECTED" -> {
                title = "Vehicle Rejected";
                message = "Your vehicle (" +
                        savedVehicle.getVin() +
                        ") has been rejected.";
                type = "ERROR";
            }

            default -> {
                title = "Vehicle Status Updated";
                message = "Vehicle status changed to " + status;
                type = "INFO";
            }
        }

        notificationService.createNotification(
                savedVehicle.getOwner().getId(),
                title,
                message,
                type
        );

        return mapToResponseDTO(savedVehicle);
    }

    private VehicleResponseDTO mapToResponseDTO(Vehicle vehicle) {
        return VehicleResponseDTO.builder()
                .id(vehicle.getId())
                .vin(vehicle.getVin())
                .make(vehicle.getMake())
                .model(vehicle.getModel())
                .year(vehicle.getYear())
                .color(vehicle.getColor())
                .fuelType(vehicle.getFuelType())
                .transmission(vehicle.getTransmission())
                .engineCapacity(vehicle.getEngineCapacity())
                .chassisNumber(vehicle.getChassisNumber())
                .vehicleType(vehicle.getVehicleType())
                .status(vehicle.getStatus())
                .ownerId(vehicle.getOwner().getId())
                .ownerName(vehicle.getOwner().getFirstName() + " " + vehicle.getOwner().getLastName())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> getAllVehicles(int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return vehicleRepository
                .findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> getCurrentUserVehicles(
            int page,
            int size) {

        User currentUser = userService.getCurrentUser();

        Pageable pageable = PageRequest.of(page, size);

        return vehicleRepository
                .findByOwnerId(currentUser.getId(), pageable)
                .map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleResponseDTO> getVehiclesByStatus(String status) {

        return vehicleRepository
                .findByStatus(status)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByVin(String vin) {
        return vehicleRepository.existsByVin(vin);
    }
}