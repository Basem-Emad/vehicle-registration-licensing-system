package com.vrls.service.impl;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.DuplicateResourceException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.UserService;
import com.vrls.service.VehicleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

        return mapToResponseDTO(vehicleRepository.save(vehicle));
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
    public VehicleResponseDTO updateVehicleStatus(Long id, String status) {
        log.info("Updating status for vehicle ID: {} to {}", id, status);
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + id));

        vehicle.setStatus(status);
        return mapToResponseDTO(vehicleRepository.save(vehicle));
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
}