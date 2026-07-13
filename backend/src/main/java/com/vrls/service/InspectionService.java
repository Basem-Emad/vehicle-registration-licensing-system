package com.vrls.service;

import com.vrls.dto.request.CompleteInspectionRequestDTO;
import com.vrls.dto.request.ScheduleInspectionRequestDTO;
import com.vrls.dto.response.InspectionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InspectionService {

    InspectionResponseDTO scheduleInspection(
            ScheduleInspectionRequestDTO dto
    );

    InspectionResponseDTO completeInspection(
            Long id,
            CompleteInspectionRequestDTO dto
    );

    InspectionResponseDTO getInspectionById(Long id);

    List<InspectionResponseDTO> getVehicleInspections(Long vehicleId);

    List<InspectionResponseDTO> getUpcomingInspections();

    Page<InspectionResponseDTO> getVehicleInspections(
            Long vehicleId,
            Pageable pageable
    );
}