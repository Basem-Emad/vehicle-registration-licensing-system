package com.vrls.service.impl;

import com.vrls.dto.request.CompleteInspectionRequestDTO;
import com.vrls.dto.request.ScheduleInspectionRequestDTO;
import com.vrls.dto.response.InspectionResponseDTO;
import com.vrls.entity.Inspection;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.InspectionRepository;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.InspectionService;
import com.vrls.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InspectionServiceImpl implements InspectionService {

    private final InspectionRepository inspectionRepository;
    private final VehicleRepository vehicleRepository;
    private final UserService userService;

    @Override
    @Transactional
    public InspectionResponseDTO scheduleInspection(ScheduleInspectionRequestDTO dto) {
        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        User inspector = userService.getCurrentUser();

        Inspection inspection = Inspection.builder()
                .inspectionNumber("INS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .vehicle(vehicle)
                .user(vehicle.getOwner())
                .inspector(inspector)
                .inspectionDate(LocalDate.now())
                .inspectionType(dto.getInspectionType())
                .appointmentDate(dto.getAppointmentDate())
                .appointmentTime(dto.getAppointmentTime())
                .status("SCHEDULED")
                .build();

        return mapToResponseDTO(inspectionRepository.save(inspection));
    }

    @Override
    @Transactional
    public InspectionResponseDTO completeInspection(Long id, CompleteInspectionRequestDTO dto) {
        Inspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inspection not found"));

        inspection.setStatus(dto.getIsPassed() ? "PASSED" : "FAILED");
        inspection.setBrakesCondition(dto.getBrakesCondition());
        inspection.setTireCondition(dto.getTiresCondition());
        inspection.setLightsCondition(dto.getLightsCondition());
        inspection.setEmissionLevel(dto.getEmissionLevel());
        inspection.setRemarks(dto.getRemarks());

        if (dto.getIsPassed()) {
            inspection.setNextInspectionDate(LocalDate.now().plusYears(1));
        }

        return mapToResponseDTO(inspectionRepository.save(inspection));
    }

    @Override
    @Transactional(readOnly = true)
    public InspectionResponseDTO getInspectionById(Long id) {
        return inspectionRepository.findById(id)
                .map(this::mapToResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Inspection not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponseDTO> getVehicleInspections(Long vehicleId) {
        return inspectionRepository.findByVehicleId(vehicleId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private InspectionResponseDTO mapToResponseDTO(Inspection inspection) {
        return InspectionResponseDTO.builder()
                .id(inspection.getId())
                .vehicleId(inspection.getVehicle() != null ? inspection.getVehicle().getId() : null)
                .inspectorName(inspection.getInspector() != null ? inspection.getInspector().getUsername() : "N/A")
                .inspectionDate(inspection.getInspectionDate())
                .status(inspection.getStatus())
                .remarks(inspection.getRemarks())
                .brakesCondition(inspection.getBrakesCondition())
                .tiresCondition(inspection.getTireCondition())
                .lightsCondition(inspection.getLightsCondition())
                .emissionLevel(inspection.getEmissionLevel())
                .nextInspectionDate(inspection.getNextInspectionDate())
                .build();
    }
}