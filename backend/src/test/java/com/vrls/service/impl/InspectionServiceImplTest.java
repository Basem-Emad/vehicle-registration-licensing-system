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
import com.vrls.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class InspectionServiceImplTest {

    @Mock
    private InspectionRepository inspectionRepository;

    @Mock
    private UserService userService;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private InspectionServiceImpl inspectionService;

    @Test
    void shouldScheduleInspectionSuccessfully() {

        ScheduleInspectionRequestDTO dto = new ScheduleInspectionRequestDTO();
        dto.setVehicleId(1L);
        dto.setInspectionType("ANNUAL");
        dto.setAppointmentDate(LocalDate.now().plusDays(5));
        dto.setAppointmentTime(LocalTime.of(10, 30));

        User owner = User.builder()
                .id(2L)
                .username("basem")
                .build();

        User inspector = User.builder()
                .id(10L)
                .username("inspector")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .owner(owner)
                .status("ACTIVE")
                .build();

        Inspection inspection = Inspection.builder()
                .id(1L)
                .inspectionNumber("INS-12345678")
                .vehicle(vehicle)
                .user(owner)
                .inspector(inspector)
                .inspectionDate(LocalDate.now())
                .inspectionType(dto.getInspectionType())
                .appointmentDate(dto.getAppointmentDate())
                .appointmentTime(dto.getAppointmentTime())
                .status("SCHEDULED")
                .build();

        when(vehicleRepository.findById(dto.getVehicleId()))
                .thenReturn(Optional.of(vehicle));

        when(userService.getCurrentUser())
                .thenReturn(inspector);

        when(inspectionRepository.save(any(Inspection.class)))
                .thenReturn(inspection);

        InspectionResponseDTO response =
                inspectionService.scheduleInspection(dto);

        assertNotNull(response);
        assertEquals(vehicle.getId(), response.getVehicleId());
        assertEquals("SCHEDULED", response.getStatus());
        assertEquals(inspector.getUsername(), response.getInspectorName());

        verify(vehicleRepository).findById(dto.getVehicleId());
        verify(userService).getCurrentUser();
        verify(inspectionRepository).save(any(Inspection.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenVehicleNotFound() {

        ScheduleInspectionRequestDTO dto = new ScheduleInspectionRequestDTO();
        dto.setVehicleId(1L);

        when(vehicleRepository.findById(dto.getVehicleId()))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> inspectionService.scheduleInspection(dto)
        );

        verify(vehicleRepository).findById(dto.getVehicleId());
        verify(userService, never()).getCurrentUser();
        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenVehicleIsNotActive() {

        ScheduleInspectionRequestDTO dto = new ScheduleInspectionRequestDTO();
        dto.setVehicleId(1L);
        dto.setAppointmentDate(LocalDate.now().plusDays(5));

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .status("PENDING_APPROVAL")
                .build();

        when(vehicleRepository.findById(dto.getVehicleId()))
                .thenReturn(Optional.of(vehicle));

        assertThrows(
                com.vrls.exception.BadRequestException.class,
                () -> inspectionService.scheduleInspection(dto)
        );

        verify(userService, never()).getCurrentUser();
        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenAppointmentDateIsInThePast() {

        ScheduleInspectionRequestDTO dto = new ScheduleInspectionRequestDTO();
        dto.setVehicleId(1L);
        dto.setAppointmentDate(LocalDate.now().minusDays(1));

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .status("ACTIVE")
                .build();

        when(vehicleRepository.findById(dto.getVehicleId()))
                .thenReturn(Optional.of(vehicle));

        assertThrows(
                com.vrls.exception.BadRequestException.class,
                () -> inspectionService.scheduleInspection(dto)
        );

        verify(userService, never()).getCurrentUser();
        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void shouldCompleteInspectionSuccessfullyWhenPassed() {

        Long inspectionId = 1L;

        User inspector = User.builder()
                .id(1L)
                .username("inspector")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .build();

        Inspection inspection = Inspection.builder()
                .id(inspectionId)
                .vehicle(vehicle)
                .inspector(inspector)
                .status("SCHEDULED")
                .build();

        CompleteInspectionRequestDTO dto = new CompleteInspectionRequestDTO();
        dto.setIsPassed(true);
        dto.setBrakesCondition("Good");
        dto.setTiresCondition("Good");
        dto.setLightsCondition("Good");
        dto.setEmissionLevel(new BigDecimal("1.20"));
        dto.setRemarks("Passed successfully");

        when(inspectionRepository.findById(inspectionId))
                .thenReturn(Optional.of(inspection));

        when(inspectionRepository.save(any(Inspection.class)))
                .thenReturn(inspection);

        InspectionResponseDTO response =
                inspectionService.completeInspection(inspectionId, dto);

        assertNotNull(response);
        assertEquals("PASSED", response.getStatus());
        assertEquals("Good", response.getBrakesCondition());
        assertEquals("Good", response.getTiresCondition());
        assertEquals("Good", response.getLightsCondition());
        assertNotNull(response.getNextInspectionDate());

        verify(inspectionRepository).findById(inspectionId);
        verify(inspectionRepository).save(any(Inspection.class));
    }

    @Test
    void shouldCompleteInspectionSuccessfullyWhenFailed() {

        Long inspectionId = 1L;

        User inspector = User.builder()
                .id(1L)
                .username("inspector")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .build();

        Inspection inspection = Inspection.builder()
                .id(inspectionId)
                .vehicle(vehicle)
                .inspector(inspector)
                .status("SCHEDULED")
                .build();

        CompleteInspectionRequestDTO dto = new CompleteInspectionRequestDTO();
        dto.setIsPassed(false);
        dto.setBrakesCondition("Bad");
        dto.setTiresCondition("Bad");
        dto.setLightsCondition("Bad");
        dto.setEmissionLevel(new BigDecimal("5.50"));
        dto.setRemarks("Failed");

        when(inspectionRepository.findById(inspectionId))
                .thenReturn(Optional.of(inspection));

        when(inspectionRepository.save(any(Inspection.class)))
                .thenReturn(inspection);

        InspectionResponseDTO response =
                inspectionService.completeInspection(inspectionId, dto);

        assertNotNull(response);
        assertEquals("FAILED", response.getStatus());
        assertNull(response.getNextInspectionDate());

        verify(inspectionRepository).findById(inspectionId);
        verify(inspectionRepository).save(any(Inspection.class));
    }

    @Test
    void shouldThrowBadRequestWhenInspectionAlreadyCompleted() {

        Long inspectionId = 1L;

        Inspection inspection = Inspection.builder()
                .id(inspectionId)
                .status("PASSED")
                .build();

        CompleteInspectionRequestDTO dto = new CompleteInspectionRequestDTO();
        dto.setIsPassed(true);

        when(inspectionRepository.findById(inspectionId))
                .thenReturn(Optional.of(inspection));

        assertThrows(
                com.vrls.exception.BadRequestException.class,
                () -> inspectionService.completeInspection(inspectionId, dto)
        );

        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenInspectionNotFound() {

        Long inspectionId = 1L;

        CompleteInspectionRequestDTO dto = new CompleteInspectionRequestDTO();

        when(inspectionRepository.findById(inspectionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> inspectionService.completeInspection(inspectionId, dto)
        );

        verify(inspectionRepository).findById(inspectionId);
        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void shouldGetInspectionByIdSuccessfully() {

        Long inspectionId = 1L;

        User inspector = User.builder()
                .id(1L)
                .username("inspector")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .build();

        Inspection inspection = Inspection.builder()
                .id(inspectionId)
                .vehicle(vehicle)
                .inspector(inspector)
                .inspectionDate(LocalDate.now())
                .status("PASSED")
                .remarks("Everything is good")
                .brakesCondition("Good")
                .tireCondition("Good")
                .lightsCondition("Good")
                .emissionLevel(new BigDecimal("1.25"))
                .nextInspectionDate(LocalDate.now().plusYears(1))
                .build();

        when(inspectionRepository.findById(inspectionId))
                .thenReturn(Optional.of(inspection));

        InspectionResponseDTO response =
                inspectionService.getInspectionById(inspectionId);

        assertNotNull(response);
        assertEquals(vehicle.getId(), response.getVehicleId());
        assertEquals("PASSED", response.getStatus());
        assertEquals("Good", response.getBrakesCondition());

        verify(inspectionRepository).findById(inspectionId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenGettingInspectionById() {

        Long inspectionId = 1L;

        when(inspectionRepository.findById(inspectionId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> inspectionService.getInspectionById(inspectionId)
        );

        verify(inspectionRepository).findById(inspectionId);
    }

    @Test
    void shouldGetVehicleInspectionsSuccessfully() {

        Long vehicleId = 1L;

        User inspector = User.builder()
                .id(1L)
                .username("inspector")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .build();

        Inspection inspection = Inspection.builder()
                .id(1L)
                .vehicle(vehicle)
                .inspector(inspector)
                .inspectionDate(LocalDate.now())
                .status("PASSED")
                .brakesCondition("Good")
                .tireCondition("Good")
                .lightsCondition("Good")
                .emissionLevel(new BigDecimal("1.20"))
                .build();

        when(inspectionRepository.findByVehicleId(vehicleId))
                .thenReturn(List.of(inspection));

        List<InspectionResponseDTO> response =
                inspectionService.getVehicleInspections(vehicleId);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(vehicleId, response.get(0).getVehicleId());
        assertEquals("PASSED", response.get(0).getStatus());

        verify(inspectionRepository).findByVehicleId(vehicleId);
    }

    @Test
    void shouldGetUpcomingInspectionsSuccessfully() {

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Inspection inspection = Inspection.builder()
                .id(1L)
                .vehicle(vehicle)
                .status("PASSED")
                .nextInspectionDate(LocalDate.now().plusDays(10))
                .build();

        when(inspectionRepository.findByNextInspectionDateBetween(
                any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of(inspection));

        List<InspectionResponseDTO> response =
                inspectionService.getUpcomingInspections();

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(inspectionRepository).findByNextInspectionDateBetween(
                any(LocalDate.class), any(LocalDate.class));
    }

    @Test
    void shouldGetVehicleInspectionsPagedSuccessfully() {

        Long vehicleId = 1L;

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .build();

        Inspection inspection = Inspection.builder()
                .id(1L)
                .vehicle(vehicle)
                .status("PASSED")
                .build();

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        when(inspectionRepository.findByVehicleId(vehicleId, pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(inspection)));

        org.springframework.data.domain.Page<InspectionResponseDTO> response =
                inspectionService.getVehicleInspections(vehicleId, pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(inspectionRepository).findByVehicleId(vehicleId, pageable);
    }
}