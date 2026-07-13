package com.vrls.service.impl;

import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.dto.response.FineResponseDTO;
import com.vrls.entity.Fine;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.FineRepository;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.UserService;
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
public class FineServiceImplTest {

    @Mock
    private FineRepository fineRepository;

    @Mock
    private UserService userService;

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private FineServiceImpl fineService;

    @Test
    void shouldIssueFineSuccessfully() {

        IssueFineRequestDTO dto = new IssueFineRequestDTO();
        dto.setVehicleId(1L);
        dto.setUserId(2L);
        dto.setViolationType("Speeding");
        dto.setViolationDescription("Exceeded speed limit");
        dto.setAmount(new BigDecimal("500"));
        dto.setDueDate(LocalDate.now().plusDays(30));

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        User targetUser = User.builder()
                .id(2L)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Fine savedFine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(targetUser)
                .fineNumber("FINE-12345678")
                .violationType(dto.getViolationType())
                .violationDescription(dto.getViolationDescription())
                .violationDate(LocalDate.now())
                .fineAmount(dto.getAmount())
                .totalAmount(dto.getAmount())
                .paymentStatus("UNPAID")
                .dueDate(dto.getDueDate())
                .issuedBy(officer)
                .build();

        when(vehicleRepository.findById(dto.getVehicleId()))
                .thenReturn(Optional.of(vehicle));

        when(userService.getUserById(dto.getUserId()))
                .thenReturn(targetUser);

        when(userService.getCurrentUser())
                .thenReturn(officer);

        when(fineRepository.save(any(Fine.class)))
                .thenReturn(savedFine);

        FineResponseDTO response = fineService.issueFine(dto);

        assertNotNull(response);
        assertEquals(savedFine.getFineNumber(), response.getFineNumber());
        assertEquals(dto.getViolationType(), response.getViolationType());
        assertEquals("UNPAID", response.getPaymentStatus());
        assertEquals(dto.getAmount(), response.getAmount());

        verify(vehicleRepository).findById(dto.getVehicleId());
        verify(userService).getUserById(dto.getUserId());
        verify(userService).getCurrentUser();
        verify(fineRepository).save(any(Fine.class));
    }

    @Test
    void shouldGetFineByIdSuccessfully() {

        Long fineId = 1L;

        User user = User.builder()
                .id(2L)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Fine fine = Fine.builder()
                .id(fineId)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .violationDescription("Exceeded speed limit")
                .violationDate(LocalDate.now())
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findById(fineId))
                .thenReturn(Optional.of(fine));

        FineResponseDTO response = fineService.getFineById(fineId);

        assertNotNull(response);
        assertEquals(fineId, response.getId());
        assertEquals("FINE-12345678", response.getFineNumber());
        assertEquals("Speeding", response.getViolationType());
        assertEquals("UNPAID", response.getPaymentStatus());

        verify(fineRepository).findById(fineId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenFineDoesNotExist() {

        Long fineId = 1L;

        when(fineRepository.findById(fineId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> fineService.getFineById(fineId)
        );

        verify(fineRepository).findById(fineId);
    }

    @Test
    void shouldGetUserAllFinesSuccessfully() {

        Long userId = 2L;

        User user = User.builder()
                .id(userId)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .violationDescription("Exceeded speed limit")
                .violationDate(LocalDate.now())
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findByUserId(userId))
                .thenReturn(List.of(fine));

        List<FineResponseDTO> response =
                fineService.getUserAllFines(userId);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("FINE-12345678", response.get(0).getFineNumber());
        assertEquals("Speeding", response.get(0).getViolationType());

        verify(fineRepository).findByUserId(userId);
    }

    @Test
    void shouldGetUserUnpaidFinesSuccessfully() {

        Long userId = 2L;

        User user = User.builder()
                .id(userId)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .violationDescription("Exceeded speed limit")
                .violationDate(LocalDate.now())
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findByUserIdAndPaymentStatus(userId, "UNPAID"))
                .thenReturn(List.of(fine));

        List<FineResponseDTO> response =
                fineService.getUserUnpaidFines(userId);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("UNPAID", response.get(0).getPaymentStatus());

        verify(fineRepository)
                .findByUserIdAndPaymentStatus(userId, "UNPAID");
    }

    @Test
    void shouldPayFineSuccessfully() {

        Long fineId = 1L;

        User user = User.builder()
                .id(2L)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Fine fine = Fine.builder()
                .id(fineId)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findById(fineId))
                .thenReturn(Optional.of(fine));

        when(fineRepository.save(any(Fine.class)))
                .thenReturn(fine);

        FineResponseDTO response =
                fineService.payFine(
                        fineId,
                        "VISA",
                        "TXN123456");

        assertNotNull(response);
        assertEquals("PAID", response.getPaymentStatus());
        assertEquals("VISA", response.getPaymentMethod());
        assertEquals("TXN123456", response.getTransactionId());

        verify(fineRepository).findById(fineId);
        verify(fineRepository).save(any(Fine.class));
    }

    @Test
    void shouldThrowBadRequestWhenFineAlreadyPaid() {

        Long fineId = 1L;

        Fine fine = Fine.builder()
                .id(fineId)
                .paymentStatus("PAID")
                .build();

        when(fineRepository.findById(fineId))
                .thenReturn(Optional.of(fine));

        assertThrows(
                BadRequestException.class,
                () -> fineService.payFine(
                        fineId,
                        "VISA",
                        "TXN123456")
        );

        verify(fineRepository).findById(fineId);
        verify(fineRepository, never()).save(any(Fine.class));
    }

    @Test
    void shouldThrowResourceNotFoundWhenIssuingFineForUnknownVehicle() {

        IssueFineRequestDTO dto = new IssueFineRequestDTO();
        dto.setVehicleId(1L);

        when(vehicleRepository.findById(dto.getVehicleId()))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> fineService.issueFine(dto)
        );

        verify(vehicleRepository).findById(dto.getVehicleId());
        verify(fineRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundWhenPayingNonExistingFine() {

        Long fineId = 1L;

        when(fineRepository.findById(fineId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> fineService.payFine(
                        fineId,
                        "VISA",
                        "TXN123456")
        );

        verify(fineRepository).findById(fineId);
        verify(fineRepository, never()).save(any(Fine.class));
    }

    @Test
    void shouldGetCurrentUserFinesSuccessfully() {

        Long userId = 2L;

        User user = User.builder()
                .id(userId)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(fineRepository.findByUserId(userId))
                .thenReturn(List.of(fine));

        List<FineResponseDTO> response =
                fineService.getCurrentUserFines();

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(userService).getCurrentUser();
        verify(fineRepository).findByUserId(userId);
    }

    @Test
    void shouldGetCurrentUserUnpaidFinesSuccessfully() {

        Long userId = 2L;

        User user = User.builder()
                .id(userId)
                .username("basem")
                .build();

        User officer = User.builder()
                .id(10L)
                .username("officer")
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(fineRepository.findByUserIdAndPaymentStatus(userId, "UNPAID"))
                .thenReturn(List.of(fine));

        List<FineResponseDTO> response =
                fineService.getCurrentUserUnpaidFines();

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(userService).getCurrentUser();
        verify(fineRepository).findByUserIdAndPaymentStatus(userId, "UNPAID");
    }

    @Test
    void shouldGetAllFinesSuccessfully() {

        User user = User.builder().id(2L).build();
        User officer = User.builder().id(10L).build();
        Vehicle vehicle = Vehicle.builder().id(1L).build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .violationType("Speeding")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findAll()).thenReturn(List.of(fine));

        List<FineResponseDTO> response = fineService.getAllFines();

        assertNotNull(response);
        assertEquals(1, response.size());

        verify(fineRepository).findAll();
    }

    @Test
    void shouldGetFinesByStatusSuccessfully() {

        User user = User.builder().id(2L).build();
        User officer = User.builder().id(10L).build();
        Vehicle vehicle = Vehicle.builder().id(1L).build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .status("ISSUED")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findByStatus("ISSUED"))
                .thenReturn(List.of(fine));

        List<FineResponseDTO> response =
                fineService.getFinesByStatus("ISSUED");

        assertEquals(1, response.size());

        verify(fineRepository).findByStatus("ISSUED");
    }

    @Test
    void shouldGetFinesByPaymentStatusSuccessfully() {

        User user = User.builder().id(2L).build();
        User officer = User.builder().id(10L).build();
        Vehicle vehicle = Vehicle.builder().id(1L).build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        when(fineRepository.findByPaymentStatus("UNPAID"))
                .thenReturn(List.of(fine));

        List<FineResponseDTO> response =
                fineService.getFinesByPaymentStatus("UNPAID");

        assertEquals(1, response.size());

        verify(fineRepository).findByPaymentStatus("UNPAID");
    }

    @Test
    void shouldGetUserAllFinesPagedSuccessfully() {

        Long userId = 2L;

        User user = User.builder().id(userId).build();
        User officer = User.builder().id(10L).build();
        Vehicle vehicle = Vehicle.builder().id(1L).build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        when(fineRepository.findByUserId(userId, pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(fine)));

        org.springframework.data.domain.Page<FineResponseDTO> response =
                fineService.getUserAllFines(userId, pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(fineRepository).findByUserId(userId, pageable);
    }

    @Test
    void shouldGetFinesByPaymentStatusPagedSuccessfully() {

        User user = User.builder().id(2L).build();
        User officer = User.builder().id(10L).build();
        Vehicle vehicle = Vehicle.builder().id(1L).build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        when(fineRepository.findByPaymentStatus("UNPAID", pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(fine)));

        org.springframework.data.domain.Page<FineResponseDTO> response =
                fineService.getFinesByPaymentStatus("UNPAID", pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(fineRepository).findByPaymentStatus("UNPAID", pageable);
    }

    @Test
    void shouldGetFinesByStatusPagedSuccessfully() {

        User user = User.builder().id(2L).build();
        User officer = User.builder().id(10L).build();
        Vehicle vehicle = Vehicle.builder().id(1L).build();

        Fine fine = Fine.builder()
                .id(1L)
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-12345678")
                .status("ISSUED")
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(0, 10);

        when(fineRepository.findByStatus("ISSUED", pageable))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(
                        List.of(fine)));

        org.springframework.data.domain.Page<FineResponseDTO> response =
                fineService.getFinesByStatus("ISSUED", pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(fineRepository).findByStatus("ISSUED", pageable);
    }
}
