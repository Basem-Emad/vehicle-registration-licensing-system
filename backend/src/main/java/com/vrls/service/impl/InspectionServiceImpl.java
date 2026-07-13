package com.vrls.service.impl;

import com.vrls.dto.request.CompleteInspectionRequestDTO;
import com.vrls.dto.request.ScheduleInspectionRequestDTO;
import com.vrls.dto.response.InspectionResponseDTO;
import com.vrls.entity.Inspection;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.InspectionRepository;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.InspectionService;
import com.vrls.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

        if (!"ACTIVE".equalsIgnoreCase(vehicle.getStatus())) {
            throw new BadRequestException("Inspection can only be scheduled for active vehicles");
        }

        if (dto.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Appointment date cannot be in the past");
        }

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

        if (!"SCHEDULED".equals(inspection.getStatus())) {
            throw new BadRequestException("Inspection has already been completed");
        }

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
                .toList();
    }

    private InspectionResponseDTO mapToResponseDTO(Inspection inspection) {

        Vehicle vehicle = inspection.getVehicle();
        User inspector = inspection.getInspector();

        return InspectionResponseDTO.builder()
                .id(inspection.getId())
                .vehicleId(vehicle != null ? vehicle.getId() : null)
                .inspectorName(inspector != null ? inspector.getUsername() : null)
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

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponseDTO> getUpcomingInspections() {

        return inspectionRepository
                .findByNextInspectionDateBetween(
                        LocalDate.now(),
                        LocalDate.now().plusDays(30)
                )
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InspectionResponseDTO> getVehicleInspections(
            Long vehicleId,
            Pageable pageable) {

        return inspectionRepository
                .findByVehicleId(vehicleId, pageable)
                .map(this::mapToResponseDTO);
    }


}