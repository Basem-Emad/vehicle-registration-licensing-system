package com.vrls.service;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface VehicleService {

    VehicleResponseDTO registerVehicle(VehicleRequestDTO dto);

    VehicleResponseDTO getVehicleById(Long id);

    List<VehicleResponseDTO> getCurrentUserVehicles();

    VehicleResponseDTO updateVehicleStatus(Long id, String status);

    Page<VehicleResponseDTO> getAllVehicles(
            int page,
            int size
    );

    VehicleResponseDTO updateVehicle(
            Long id,
            VehicleRequestDTO dto
    );

    void deleteVehicle(Long id);

    Page<VehicleResponseDTO> getCurrentUserVehicles(
            int page,
            int size
    );

    List<VehicleResponseDTO> getVehiclesByStatus(String status);

    boolean existsByVin(String vin);
}