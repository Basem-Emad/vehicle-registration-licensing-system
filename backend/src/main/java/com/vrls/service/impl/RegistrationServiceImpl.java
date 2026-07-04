package com.vrls.service.impl;

import com.vrls.dto.response.RegistrationResponseDTO;
import com.vrls.entity.Registration;
import com.vrls.entity.Vehicle;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.RegistrationRepository;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final VehicleRepository vehicleRepository;

    @Override
    @Transactional
    public RegistrationResponseDTO registerVehicle(Registration registration) {
        Vehicle vehicle = vehicleRepository.findById(registration.getVehicle().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        registration.setRegistrationNumber(UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        registration.setStatus("PENDING");
        registration.setRegistrationDate(LocalDate.now());
        registration.setExpiryDate(LocalDate.now().plusYears(1));

        Registration savedRegistration = registrationRepository.save(registration);
        return mapToResponseDTO(savedRegistration);
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationResponseDTO getRegistrationById(Long id) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        return mapToResponseDTO(registration);
    }

    @Override
    @Transactional
    public RegistrationResponseDTO approveRegistration(Long id) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));

        if (!"PENDING".equals(registration.getStatus())) {
            throw new BadRequestException("Only pending registrations can be approved");
        }
        registration.setStatus("APPROVED");
        return mapToResponseDTO(registrationRepository.save(registration));
    }

    @Override
    @Transactional
    public RegistrationResponseDTO rejectRegistration(Long id, String reason) {
        Registration registration = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));

        registration.setStatus("REJECTED");
        registration.setRejectionReason(reason);
        return mapToResponseDTO(registrationRepository.save(registration));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationResponseDTO> getUserRegistrations(Long userId) {
        return registrationRepository.findByUserId(userId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationResponseDTO> getExpiredRegistrations() {
        return registrationRepository.findAll().stream()
                .filter(reg -> reg.getExpiryDate().isBefore(LocalDate.now()) && "APPROVED".equals(reg.getStatus()))
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    private RegistrationResponseDTO mapToResponseDTO(Registration reg) {
        return RegistrationResponseDTO.builder()
                .id(reg.getId())
                .registrationNumber(reg.getRegistrationNumber())
                .status(reg.getStatus())
                .registrationDate(reg.getRegistrationDate())
                .expiryDate(reg.getExpiryDate())
                .vehicleId(reg.getVehicle() != null ? reg.getVehicle().getId() : null)
                .build();
    }
}