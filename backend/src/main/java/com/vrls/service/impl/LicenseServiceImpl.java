package com.vrls.service.impl;

import com.vrls.dto.request.IssueLicenseRequestDTO;
import com.vrls.dto.request.RenewLicenseRequestDTO;
import com.vrls.dto.response.LicenseResponseDTO;
import com.vrls.entity.License;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.LicenseRepository;
import com.vrls.entity.User;
import com.vrls.repository.UserRepository;
import com.vrls.service.LicenseService;
import com.vrls.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LicenseServiceImpl implements LicenseService {

    private final LicenseRepository licenseRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    private LicenseResponseDTO mapToResponseDTO(License license) {

        return LicenseResponseDTO.builder()
                .id(license.getId())
                .userId(
                        license.getUser() != null
                                ? license.getUser().getId()
                                : null
                )
                .licenseNumber(license.getLicenseNumber())
                .licenseClass(license.getLicenseClass())
                .status(license.getStatus())
                .issueDate(license.getIssueDate())
                .expiryDate(license.getExpiryDate())
                .feePaid(Boolean.TRUE.equals(license.getFeePaid()))
                .build();
    }
    @Override
    @Transactional
    public LicenseResponseDTO renewLicense(
            RenewLicenseRequestDTO dto) {

        User currentUser = userService.getCurrentUser();

        License license = licenseRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "License not found"));

        if (!"ACTIVE".equalsIgnoreCase(license.getStatus())) {
            throw new BadRequestException("Only active licenses can be renewed");
        }

        license.setIssueDate(LocalDate.now());
        license.setExpiryDate(LocalDate.now().plusYears(5));
        license.setLicenseClass(dto.getLicenseClass());

        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            license.setNotes(dto.getNotes());
        }

        return mapToResponseDTO(
                licenseRepository.save(license));
    }

    @Override
    @Transactional(readOnly = true)
    public LicenseResponseDTO getLicenseById(Long id) {
        License license = licenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("License not found with id: " + id));
        return mapToResponseDTO(license);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LicenseResponseDTO> getExpiredLicenses() {
        return  licenseRepository.findByExpiryDateBefore(LocalDate.now())
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public LicenseResponseDTO payLicenseFee(
            Long id,
            String paymentMethod,
            String transactionId) {

        License license = licenseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "License not found"));

        if (Boolean.TRUE.equals(license.getFeePaid())) {
            throw new BadRequestException(
                    "License fee already paid");
        }

        license.setFeePaid(true);

        return mapToResponseDTO(
                licenseRepository.save(license));
    }

    @Override
    @Transactional
    public LicenseResponseDTO issueLicense(
            IssueLicenseRequestDTO dto) {

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));

        if (!user.isActive()) {
            throw new BadRequestException("Cannot issue license for inactive user");
        }

        if (licenseRepository.findByUserId(user.getId()).isPresent()) {
            throw new BadRequestException(
                    "User already has a license");
        }

        License license = License.builder()
                .user(user)
                .issuedBy(userService.getCurrentUser())
                .licenseNumber(
                        "LIC-" + java.util.UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase())
                .licenseClass(dto.getLicenseClass())
                .licenseType(dto.getLicenseType())
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(5))
                .status("ACTIVE")
                .feeAmount(new BigDecimal("500.00"))
                .feePaid(false)
                .build();

        return mapToResponseDTO(
                licenseRepository.save(license));
    }

    @Override
    @Transactional(readOnly = true)
    public LicenseResponseDTO getCurrentUserLicense() {

        User currentUser = userService.getCurrentUser();

        License license = licenseRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("License not found"));

        return mapToResponseDTO(license);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LicenseResponseDTO> getExpiredLicenses(
            Pageable pageable) {

        return licenseRepository
                .findByExpiryDateBefore(LocalDate.now(), pageable)
                .map(this::mapToResponseDTO);
    }
}