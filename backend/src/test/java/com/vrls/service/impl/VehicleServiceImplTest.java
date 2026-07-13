package com.vrls.service.impl;

import com.vrls.exception.DuplicateResourceException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.NotificationService;
import com.vrls.service.UserService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private VehicleServiceImpl vehicleService;


    @Test
    void shouldRegisterVehicleSuccessfully() {

        VehicleRequestDTO dto = new VehicleRequestDTO();
        dto.setVin("ABC123456789");
        dto.setMake("Toyota");
        dto.setModel("Corolla");
        dto.setYear(2024);
        dto.setColor("Black");
        dto.setFuelType("Gasoline");
        dto.setTransmission("Automatic");
        dto.setEngineCapacity(String.valueOf(1600));
        dto.setChassisNumber("CH123456");
        dto.setVehicleType("SEDAN");

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Vehicle savedVehicle = Vehicle.builder()
                .id(1L)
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
                .owner(user)
                .build();

        when(vehicleRepository.existsByVin(dto.getVin())).thenReturn(false);
        when(userService.getCurrentUser()).thenReturn(user);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(savedVehicle);

        VehicleResponseDTO response = vehicleService.registerVehicle(dto);

        assertNotNull(response);
        assertEquals(dto.getVin(), response.getVin());
        assertEquals(dto.getMake(), response.getMake());
        assertEquals(dto.getModel(), response.getModel());
        assertEquals("PENDING_APPROVAL", response.getStatus());

        verify(vehicleRepository).existsByVin(dto.getVin());
        verify(userService).getCurrentUser();
        verify(vehicleRepository).save(any(Vehicle.class));
        verify(notificationService).createNotification(
                eq(user.getId()), anyString(), anyString(), anyString());
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenVinAlreadyExists() {

        VehicleRequestDTO dto = new VehicleRequestDTO();
        dto.setVin("ABC123456789");

        when(vehicleRepository.existsByVin(dto.getVin())).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> vehicleService.registerVehicle(dto)
        );

        verify(vehicleRepository).existsByVin(dto.getVin());
        verify(vehicleRepository, never()).save(any(Vehicle.class));

    }

    @Test
    void shouldGetVehicleByIdSuccessfully() {

        Long vehicleId = 1L;

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .vin("ABC123456789")
                .make("Toyota")
                .model("Corolla")
                .year(2024)
                .color("Black")
                .fuelType("Gasoline")
                .transmission("Automatic")
                .engineCapacity("1600")
                .chassisNumber("CH123456")
                .vehicleType("SEDAN")
                .status("APPROVED")
                .owner(user)
                .build();

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        VehicleResponseDTO response =
                vehicleService.getVehicleById(vehicleId);

        assertNotNull(response);
        assertEquals(vehicleId, response.getId());
        assertEquals(vehicle.getVin(), response.getVin());
        assertEquals(vehicle.getMake(), response.getMake());
        assertEquals(vehicle.getModel(), response.getModel());
        assertEquals(vehicle.getStatus(), response.getStatus());

        verify(vehicleRepository).findById(vehicleId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenVehicleDoesNotExist() {

        Long vehicleId = 1L;

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.getVehicleById(vehicleId)
        );
        verify(vehicleRepository).findById(vehicleId);
    }

    @Test
    void shouldGetCurrentUserVehiclesSuccessfully() {

        Long userId = 1L;

        User user = User.builder()
                .id(userId)
                .username("basem")
                .firstName("Basem")
                .lastName("Emad")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .vin("ABC123456789")
                .make("Toyota")
                .model("Corolla")
                .year(2024)
                .color("Black")
                .fuelType("Gasoline")
                .transmission("Automatic")
                .engineCapacity("1600")
                .chassisNumber("CH123456")
                .vehicleType("SEDAN")
                .status("APPROVED")
                .owner(user)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(vehicleRepository.findByOwnerId(userId))
                .thenReturn(List.of(vehicle));

        List<VehicleResponseDTO> response =
                vehicleService.getCurrentUserVehicles();

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(vehicle.getVin(), response.get(0).getVin());
        assertEquals(vehicle.getMake(), response.get(0).getMake());
        assertEquals(vehicle.getModel(), response.get(0).getModel());
        assertEquals(vehicle.getStatus(), response.get(0).getStatus());
        assertEquals(user.getId(), response.get(0).getOwnerId());
        assertEquals("Basem Emad", response.get(0).getOwnerName());

        verify(userService).getCurrentUser();
        verify(vehicleRepository).findByOwnerId(userId);
    }

    @Test
    void shouldUpdateVehicleStatusSuccessfully() {

        Long vehicleId = 1L;

        User user = User.builder()
                .id(1L)
                .username("basem")
                .firstName("Basem")
                .lastName("Emad")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .vin("ABC123456789")
                .make("Toyota")
                .model("Corolla")
                .year(2024)
                .color("Black")
                .fuelType("Gasoline")
                .transmission("Automatic")
                .engineCapacity("1600")
                .chassisNumber("CH123456")
                .vehicleType("SEDAN")
                .status("PENDING_APPROVAL")
                .owner(user)
                .build();

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        when(vehicleRepository.save(any(Vehicle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VehicleResponseDTO response =
                vehicleService.updateVehicleStatus(vehicleId, "APPROVED");

        assertNotNull(response);

        assertEquals("APPROVED", response.getStatus());
        assertEquals(vehicleId, response.getId());
        assertEquals(vehicle.getVin(), response.getVin());

        verify(vehicleRepository).findById(vehicleId);
        verify(vehicleRepository).save(vehicle);
        verify(notificationService).createNotification(
                eq(user.getId()), anyString(), anyString(), anyString());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenUpdatingVehicleStatus() {

        Long vehicleId = 1L;

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.updateVehicleStatus(vehicleId, "APPROVED")
        );

        verify(vehicleRepository).findById(vehicleId);
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenStatusIsInvalid() {

        Long vehicleId = 1L;

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .status("PENDING_APPROVAL")
                .build();

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        assertThrows(
                IllegalArgumentException.class,
                () -> vehicleService.updateVehicleStatus(vehicleId, "INVALID")
        );

        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldUpdateVehicleSuccessfully() {

        Long vehicleId = 1L;

        User owner = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .vin("ABC123456789")
                .make("Toyota")
                .model("Corolla")
                .status("APPROVED")
                .owner(owner)
                .build();

        VehicleRequestDTO dto = new VehicleRequestDTO();
        dto.setVin("ABC123456789");
        dto.setMake("Toyota");
        dto.setModel("Camry");
        dto.setYear(2024);
        dto.setColor("White");
        dto.setFuelType("Gasoline");
        dto.setTransmission("Automatic");
        dto.setEngineCapacity("2000");
        dto.setChassisNumber("CH654321");
        dto.setVehicleType("SEDAN");

        when(userService.getCurrentUser()).thenReturn(owner);
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VehicleResponseDTO response =
                vehicleService.updateVehicle(vehicleId, dto);

        assertNotNull(response);
        assertEquals("Camry", response.getModel());
        assertEquals("PENDING_APPROVAL", response.getStatus());

        verify(vehicleRepository).save(any(Vehicle.class));
        verify(notificationService).createNotification(
                eq(owner.getId()), anyString(), anyString(), anyString());
    }

    @Test
    void shouldThrowResourceNotFoundWhenUpdatingVehicleOwnedByAnotherUser() {

        Long vehicleId = 1L;

        User owner = User.builder().id(1L).build();
        User otherUser = User.builder().id(2L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .vin("ABC123456789")
                .owner(owner)
                .build();

        VehicleRequestDTO dto = new VehicleRequestDTO();
        dto.setVin("ABC123456789");

        when(userService.getCurrentUser()).thenReturn(otherUser);
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.updateVehicle(vehicleId, dto)
        );

        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenUpdatingToExistingVin() {

        Long vehicleId = 1L;

        User owner = User.builder().id(1L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .vin("ABC123456789")
                .owner(owner)
                .build();

        VehicleRequestDTO dto = new VehicleRequestDTO();
        dto.setVin("NEW999999999");

        when(userService.getCurrentUser()).thenReturn(owner);
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));
        when(vehicleRepository.existsByVin(dto.getVin())).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> vehicleService.updateVehicle(vehicleId, dto)
        );

        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    void shouldDeleteVehicleSuccessfully() {

        Long vehicleId = 1L;

        User owner = User.builder().id(1L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .vin("ABC123456789")
                .owner(owner)
                .build();

        when(userService.getCurrentUser()).thenReturn(owner);
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        vehicleService.deleteVehicle(vehicleId);

        verify(vehicleRepository).delete(vehicle);
        verify(notificationService).createNotification(
                eq(owner.getId()), anyString(), anyString(), anyString());
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingVehicleOwnedByAnotherUser() {

        Long vehicleId = 1L;

        User owner = User.builder().id(1L).build();
        User otherUser = User.builder().id(2L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .owner(owner)
                .build();

        when(userService.getCurrentUser()).thenReturn(otherUser);
        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicle));

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.deleteVehicle(vehicleId)
        );

        verify(vehicleRepository, never()).delete(any(Vehicle.class));
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingUnknownVehicle() {

        Long vehicleId = 1L;

        when(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehicleService.deleteVehicle(vehicleId)
        );

        verify(vehicleRepository, never()).delete(any(Vehicle.class));
    }

    @Test
    void shouldGetAllVehiclesSuccessfully() {

        User user = User.builder().id(1L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .vin("ABC123456789")
                .owner(user)
                .status("APPROVED")
                .build();

        when(vehicleRepository.findAll(
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(vehicle)));

        org.springframework.data.domain.Page<VehicleResponseDTO> response =
                vehicleService.getAllVehicles(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(vehicleRepository).findAll(
                any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void shouldGetCurrentUserVehiclesPagedSuccessfully() {

        Long userId = 1L;

        User user = User.builder().id(userId).build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .vin("ABC123456789")
                .owner(user)
                .status("APPROVED")
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(vehicleRepository.findByOwnerId(
                eq(userId),
                any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(vehicle)));

        org.springframework.data.domain.Page<VehicleResponseDTO> response =
                vehicleService.getCurrentUserVehicles(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(vehicleRepository).findByOwnerId(
                eq(userId),
                any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void shouldGetVehiclesByStatusSuccessfully() {

        User user = User.builder().id(1L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .vin("ABC123456789")
                .owner(user)
                .status("PENDING_APPROVAL")
                .build();

        when(vehicleRepository.findByStatus("PENDING_APPROVAL"))
                .thenReturn(List.of(vehicle));

        List<VehicleResponseDTO> response =
                vehicleService.getVehiclesByStatus("PENDING_APPROVAL");

        assertEquals(1, response.size());
        assertEquals("PENDING_APPROVAL", response.get(0).getStatus());

        verify(vehicleRepository).findByStatus("PENDING_APPROVAL");
    }

    @Test
    void shouldReturnTrueWhenVinExists() {

        when(vehicleRepository.existsByVin("ABC123456789")).thenReturn(true);

        assertTrue(vehicleService.existsByVin("ABC123456789"));

        verify(vehicleRepository).existsByVin("ABC123456789");
    }

    @Test
    void shouldReturnFalseWhenVinDoesNotExist() {

        when(vehicleRepository.existsByVin("ABC123456789")).thenReturn(false);

        assertFalse(vehicleService.existsByVin("ABC123456789"));

        verify(vehicleRepository).existsByVin("ABC123456789");
    }
}