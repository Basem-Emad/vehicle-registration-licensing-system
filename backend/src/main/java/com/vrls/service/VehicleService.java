package com.vrls.service;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import java.util.List;

public interface VehicleService {
    VehicleResponseDTO registerVehicle(VehicleRequestDTO dto);
    VehicleResponseDTO getVehicleById(Long id);
    List<VehicleResponseDTO> getCurrentUserVehicles();
    VehicleResponseDTO updateVehicleStatus(Long id, String status);
}