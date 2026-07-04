package com.vrls.service;

import com.vrls.dto.request.ScheduleInspectionRequestDTO;
import com.vrls.dto.request.CompleteInspectionRequestDTO;
import com.vrls.dto.response.InspectionResponseDTO;
import java.util.List;

public interface InspectionService {
    InspectionResponseDTO scheduleInspection(ScheduleInspectionRequestDTO dto);
    InspectionResponseDTO completeInspection(Long id, CompleteInspectionRequestDTO dto);
    InspectionResponseDTO getInspectionById(Long id);
    List<InspectionResponseDTO> getVehicleInspections(Long vehicleId);
}