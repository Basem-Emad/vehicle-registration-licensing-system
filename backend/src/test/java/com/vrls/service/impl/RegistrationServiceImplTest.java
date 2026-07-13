package com.vrls.service.impl;

import com.vrls.entity.Registration;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.*;
import com.vrls.dto.response.RegistrationResponseDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceImplTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private RegistrationServiceImpl registrationService;



    @Test
    void shouldRegisterVehicleSuccessfully() {

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .vehicle(vehicle)
                .user(user)
                .registrationType("NEW")
                .feeAmount(new BigDecimal("500"))
                .build();

        Registration savedRegistration = Registration.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG123456")
                .registrationType("NEW")
                .status("PENDING")
                .registrationDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(1))
                .feeAmount(new BigDecimal("500"))
                .build();

        when(vehicleRepository.findById(vehicle.getId()))
                .thenReturn(Optional.of(vehicle));

        when(registrationRepository.save(any(Registration.class)))
                .thenReturn(savedRegistration);

        RegistrationResponseDTO response =
                registrationService.registerVehicle(registration);

        assertNotNull(response);
        assertEquals(savedRegistration.getRegistrationNumber(), response.getRegistrationNumber());
        assertEquals("PENDING", response.getStatus());
        assertEquals(vehicle.getId(), response.getVehicleId());

        verify(vehicleRepository).findById(vehicle.getId());
        verify(registrationRepository).save(any(Registration.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenVehicleNotFound() {

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Registration registration = Registration.builder()
                .vehicle(vehicle)
                .build();

        when(vehicleRepository.findById(vehicle.getId()))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> registrationService.registerVehicle(registration)
        );

        verify(vehicleRepository).findById(vehicle.getId());
        verify(registrationRepository, never()).save(any());
    }

    @Test
    void shouldGetRegistrationByIdSuccessfully() {

        Long registrationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(registrationId)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG123456")
                .status("APPROVED")
                .registrationDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(1))
                .build();

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.of(registration));

        RegistrationResponseDTO response =
                registrationService.getRegistrationById(registrationId);

        assertNotNull(response);
        assertEquals(registrationId, response.getId());
        assertEquals("APPROVED", response.getStatus());
        assertEquals(vehicle.getId(), response.getVehicleId());

        verify(registrationRepository).findById(registrationId);
    }

    @Test
    void shouldApproveRegistrationSuccessfully() {

        Long registrationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(registrationId)
                .vehicle(vehicle)
                .user(user)
                .status("PENDING")
                .registrationNumber("REG123456")
                .build();

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.of(registration));

        when(registrationRepository.save(any(Registration.class)))
                .thenReturn(registration);

        RegistrationResponseDTO response =
                registrationService.approveRegistration(registrationId);

        assertNotNull(response);
        assertEquals("APPROVED", response.getStatus());

        verify(registrationRepository).findById(registrationId);
        verify(registrationRepository).save(any(Registration.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenRegistrationNotFound() {

        Long registrationId = 1L;

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> registrationService.getRegistrationById(registrationId)
        );

        verify(registrationRepository).findById(registrationId);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenRegistrationIsNotPending() {

        Long registrationId = 1L;

        Registration registration = Registration.builder()
                .id(registrationId)
                .status("APPROVED")
                .build();

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.of(registration));

        assertThrows(
                BadRequestException.class,
                () -> registrationService.approveRegistration(registrationId)
        );

        verify(registrationRepository).findById(registrationId);
        verify(registrationRepository, never()).save(any());
    }

    @Test
    void shouldRejectRegistrationSuccessfully() {

        Long registrationId = 1L;
        String reason = "Invalid documents";

        User user = User.builder()
                .id(1L)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(registrationId)
                .vehicle(vehicle)
                .user(user)
                .status("PENDING")
                .registrationNumber("REG123456")
                .build();

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.of(registration));

        when(registrationRepository.save(any(Registration.class)))
                .thenReturn(registration);

        RegistrationResponseDTO response =
                registrationService.rejectRegistration(registrationId, reason);

        assertNotNull(response);
        assertEquals("REJECTED", response.getStatus());

        verify(registrationRepository).findById(registrationId);
        verify(registrationRepository).save(any(Registration.class));
    }

    @Test
    void shouldGetUserRegistrationsSuccessfully() {

        Long userId = 1L;

        User user = User.builder()
                .id(userId)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG123456")
                .status("APPROVED")
                .registrationDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(1))
                .build();

        when(registrationRepository.findByUserId(userId))
                .thenReturn(List.of(registration));

        List<RegistrationResponseDTO> response =
                registrationService.getUserRegistrations(userId);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(vehicle.getId(), response.get(0).getVehicleId());

        verify(registrationRepository).findByUserId(userId);
    }

    @Test
    void shouldGetExpiredRegistrationsSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .owner(user)
                .build();

        Registration expiredRegistration = Registration.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG123456")
                .status("APPROVED")
                .registrationDate(LocalDate.now().minusYears(2))
                .expiryDate(LocalDate.now().minusDays(1))
                .build();

        Registration expiredPendingRegistration = Registration.builder()
                .id(2L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG654321")
                .status("PENDING")
                .registrationDate(LocalDate.now().minusYears(2))
                .expiryDate(LocalDate.now().minusDays(1))
                .build();

        when(registrationRepository.findByExpiryDateBefore(any(LocalDate.class)))
                .thenReturn(List.of(expiredRegistration, expiredPendingRegistration));

        List<RegistrationResponseDTO> response =
                registrationService.getExpiredRegistrations();

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals(expiredRegistration.getRegistrationNumber(),
                response.get(0).getRegistrationNumber());

        verify(registrationRepository).findByExpiryDateBefore(any(LocalDate.class));
    }

    @Test
    void shouldThrowBadRequestWhenApprovedRegistrationIsRejected() {

        Long registrationId = 1L;

        Registration registration = Registration.builder()
                .id(registrationId)
                .status("APPROVED")
                .build();

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.of(registration));

        assertThrows(
                BadRequestException.class,
                () -> registrationService.rejectRegistration(registrationId, "Some reason")
        );

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenRejectionReasonIsBlank() {

        Long registrationId = 1L;

        Registration registration = Registration.builder()
                .id(registrationId)
                .status("PENDING")
                .build();

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.of(registration));

        assertThrows(
                BadRequestException.class,
                () -> registrationService.rejectRegistration(registrationId, "  ")
        );

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundWhenRejectingUnknownRegistration() {

        Long registrationId = 1L;

        when(registrationRepository.findById(registrationId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> registrationService.rejectRegistration(registrationId, "reason")
        );

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenVehicleAlreadyHasRegistration() {

        User user = User.builder()
                .id(1L)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .vehicle(vehicle)
                .build();

        Registration existingRegistration = Registration.builder()
                .id(5L)
                .vehicle(vehicle)
                .build();

        when(vehicleRepository.findById(vehicle.getId()))
                .thenReturn(Optional.of(vehicle));

        when(registrationRepository.findByVehicleId(vehicle.getId()))
                .thenReturn(Optional.of(existingRegistration));

        assertThrows(
                BadRequestException.class,
                () -> registrationService.registerVehicle(registration)
        );

        verify(registrationRepository, never()).save(any());
    }

    @Test
    void shouldGetRegistrationByVehicleIdSuccessfully() {

        Long vehicleId = 1L;

        User user = User.builder().id(1L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(vehicleId)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG123456")
                .status("APPROVED")
                .build();

        when(registrationRepository.findByVehicleId(vehicleId))
                .thenReturn(Optional.of(registration));

        RegistrationResponseDTO response =
                registrationService.getRegistrationByVehicleId(vehicleId);

        assertNotNull(response);
        assertEquals("REG123456", response.getRegistrationNumber());

        verify(registrationRepository).findByVehicleId(vehicleId);
    }

    @Test
    void shouldThrowResourceNotFoundWhenNoRegistrationForVehicle() {

        Long vehicleId = 1L;

        when(registrationRepository.findByVehicleId(vehicleId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> registrationService.getRegistrationByVehicleId(vehicleId)
        );
    }

    @Test
    void shouldGetRegistrationByRegistrationNumberSuccessfully() {

        String registrationNumber = "REG123456";

        User user = User.builder().id(1L).build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber(registrationNumber)
                .status("APPROVED")
                .build();

        when(registrationRepository.findByRegistrationNumber(registrationNumber))
                .thenReturn(Optional.of(registration));

        RegistrationResponseDTO response =
                registrationService.getRegistrationByRegistrationNumber(registrationNumber);

        assertNotNull(response);
        assertEquals(registrationNumber, response.getRegistrationNumber());

        verify(registrationRepository).findByRegistrationNumber(registrationNumber);
    }

    @Test
    void shouldThrowResourceNotFoundWhenRegistrationNumberDoesNotExist() {

        String registrationNumber = "UNKNOWN";

        when(registrationRepository.findByRegistrationNumber(registrationNumber))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> registrationService.getRegistrationByRegistrationNumber(registrationNumber)
        );
    }

    @Test
    void shouldGetUserRegistrationsPagedSuccessfully() {

        Long userId = 1L;

        User user = User.builder().id(userId).build();

        Vehicle vehicle = Vehicle.builder()
                .id(10L)
                .owner(user)
                .build();

        Registration registration = Registration.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .registrationNumber("REG123456")
                .status("APPROVED")
                .build();

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        when(registrationRepository.findByUserId(userId, pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(registration)));

        org.springframework.data.domain.Page<RegistrationResponseDTO> response =
                registrationService.getUserRegistrations(userId, pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(registrationRepository).findByUserId(userId, pageable);
    }
}
