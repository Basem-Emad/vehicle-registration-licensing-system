package com.vrls.service.impl;

import com.vrls.dto.request.IssueLicenseRequestDTO;
import com.vrls.dto.request.RenewLicenseRequestDTO;
import com.vrls.dto.response.LicenseResponseDTO;
import com.vrls.entity.License;
import com.vrls.entity.User;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.LicenseRepository;
import com.vrls.repository.UserRepository;
import com.vrls.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LicenseServiceImplTest {

    @Mock
    private LicenseRepository licenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private LicenseServiceImpl licenseService;


    @Test
    void shouldIssueLicenseSuccessfully() {

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        IssueLicenseRequestDTO dto = new IssueLicenseRequestDTO();
        dto.setUserId(1L);
        dto.setLicenseClass("B");
        dto.setLicenseType("PRIVATE");

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseNumber("LIC-123")
                .licenseClass("B")
                .licenseType("PRIVATE")
                .status("ACTIVE")
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(5))
                .feePaid(false)
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        when(licenseRepository.save(any(License.class)))
                .thenReturn(license);

        LicenseResponseDTO response = licenseService.issueLicense(dto);

        assertNotNull(response);
        assertEquals("B", response.getLicenseClass());
        assertEquals("ACTIVE", response.getStatus());

        verify(userRepository).findById(1L);
        verify(licenseRepository).findByUserId(1L);
        verify(licenseRepository).save(any(License.class));
    }


    @Test
    void shouldThrowResourceNotFoundWhenUserDoesNotExist() {

        IssueLicenseRequestDTO dto = new IssueLicenseRequestDTO();
        dto.setUserId(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> licenseService.issueLicense(dto)
        );

        verify(userRepository).findById(1L);
        verify(licenseRepository, never()).save(any());
    }


    @Test
    void shouldThrowBadRequestWhenUserAlreadyHasLicense() {

        User user = User.builder()
                .id(1L)
                .build();

        IssueLicenseRequestDTO dto = new IssueLicenseRequestDTO();
        dto.setUserId(1L);

        License license = License.builder()
                .id(1L)
                .user(user)
                .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.of(license));

        assertThrows(
                BadRequestException.class,
                () -> licenseService.issueLicense(dto)
        );

        verify(licenseRepository, never()).save(any());
    }


    @Test
    void shouldGetLicenseByIdSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseNumber("LIC-123")
                .licenseClass("B")
                .status("ACTIVE")
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(5))
                .feePaid(false)
                .build();

        when(licenseRepository.findById(1L))
                .thenReturn(Optional.of(license));

        LicenseResponseDTO response =
                licenseService.getLicenseById(1L);

        assertNotNull(response);
        assertEquals("LIC-123", response.getLicenseNumber());

        verify(licenseRepository).findById(1L);
    }


    @Test
    void shouldThrowResourceNotFoundWhenLicenseDoesNotExist() {

        when(licenseRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> licenseService.getLicenseById(1L)
        );

        verify(licenseRepository).findById(1L);
    }


    @Test
    void shouldGetExpiredLicensesSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseNumber("LIC-123")
                .licenseClass("B")
                .status("EXPIRED")
                .issueDate(LocalDate.now().minusYears(6))
                .expiryDate(LocalDate.now().minusDays(1))
                .feePaid(true)
                .build();

        when(licenseRepository.findByExpiryDateBefore(any(LocalDate.class)))
                .thenReturn(List.of(license));

        List<LicenseResponseDTO> response =
                licenseService.getExpiredLicenses();

        assertEquals(1, response.size());

        verify(licenseRepository)
                .findByExpiryDateBefore(any(LocalDate.class));
    }


    @Test
    void shouldRenewLicenseSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        RenewLicenseRequestDTO dto = new RenewLicenseRequestDTO();
        dto.setLicenseClass("C");
        dto.setNotes("Renewed");

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseClass("B")
                .notes("Old")
                .status("ACTIVE")
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now())
                .build();

        when(userService.getCurrentUser())
                .thenReturn(user);

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.of(license));

        when(licenseRepository.save(any()))
                .thenReturn(license);

        LicenseResponseDTO response =
                licenseService.renewLicense(dto);

        assertNotNull(response);

        verify(userService).getCurrentUser();
        verify(licenseRepository).findByUserId(1L);
        verify(licenseRepository).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundWhenRenewingLicenseThatDoesNotExist() {

        User user = User.builder()
                .id(1L)
                .build();

        RenewLicenseRequestDTO dto = new RenewLicenseRequestDTO();
        dto.setLicenseClass("C");

        when(userService.getCurrentUser())
                .thenReturn(user);

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> licenseService.renewLicense(dto)
        );

        verify(licenseRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenRenewingNonActiveLicense() {

        User user = User.builder()
                .id(1L)
                .build();

        RenewLicenseRequestDTO dto = new RenewLicenseRequestDTO();
        dto.setLicenseClass("C");

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseClass("B")
                .status("EXPIRED")
                .build();

        when(userService.getCurrentUser())
                .thenReturn(user);

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.of(license));

        assertThrows(
                BadRequestException.class,
                () -> licenseService.renewLicense(dto)
        );

        verify(licenseRepository, never()).save(any());
    }

    @Test
    void shouldGetCurrentUserLicenseSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseNumber("LIC-123")
                .licenseClass("B")
                .status("ACTIVE")
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(5))
                .feePaid(false)
                .build();

        when(userService.getCurrentUser())
                .thenReturn(user);

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.of(license));

        LicenseResponseDTO response =
                licenseService.getCurrentUserLicense();

        assertNotNull(response);
        assertEquals("LIC-123", response.getLicenseNumber());

        verify(userService).getCurrentUser();
        verify(licenseRepository).findByUserId(1L);
    }

    @Test
    void shouldThrowResourceNotFoundWhenCurrentUserHasNoLicense() {

        User user = User.builder()
                .id(1L)
                .build();

        when(userService.getCurrentUser())
                .thenReturn(user);

        when(licenseRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> licenseService.getCurrentUserLicense()
        );
    }


    @Test
    void shouldPayLicenseFeeSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        License license = License.builder()
                .id(1L)
                .user(user)
                .feePaid(false)
                .licenseClass("B")
                .licenseNumber("LIC-123")
                .status("ACTIVE")
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(5))
                .build();

        when(licenseRepository.findById(1L))
                .thenReturn(Optional.of(license));

        when(licenseRepository.save(any()))
                .thenReturn(license);

        LicenseResponseDTO response =
                licenseService.payLicenseFee(1L, "VISA", "TXN");

        assertTrue(response.isFeePaid());

        verify(licenseRepository).save(any());
    }


    @Test
    void shouldThrowBadRequestWhenFeeAlreadyPaid() {

        License license = License.builder()
                .id(1L)
                .feePaid(true)
                .build();

        when(licenseRepository.findById(1L))
                .thenReturn(Optional.of(license));

        assertThrows(
                BadRequestException.class,
                () -> licenseService.payLicenseFee(1L, "VISA", "TXN")
        );

        verify(licenseRepository, never()).save(any());
    }


    @Test
    void shouldThrowResourceNotFoundWhenPayingNonExistingLicense() {

        when(licenseRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> licenseService.payLicenseFee(1L, "VISA", "TXN")
        );

        verify(licenseRepository, never()).save(any());
    }

    @Test
    void shouldGetExpiredLicensesPagedSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        License license = License.builder()
                .id(1L)
                .user(user)
                .licenseNumber("LIC-123")
                .licenseClass("B")
                .status("EXPIRED")
                .issueDate(LocalDate.now().minusYears(6))
                .expiryDate(LocalDate.now().minusDays(1))
                .feePaid(true)
                .build();

        Pageable pageable = PageRequest.of(0, 10);

        when(licenseRepository.findByExpiryDateBefore(
                any(LocalDate.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(license)));

        Page<LicenseResponseDTO> response =
                licenseService.getExpiredLicenses(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());

        verify(licenseRepository)
                .findByExpiryDateBefore(any(LocalDate.class), eq(pageable));
    }

}