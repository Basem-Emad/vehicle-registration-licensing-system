package com.vrls.service;

import com.vrls.dto.response.RegistrationResponseDTO;
import com.vrls.entity.Registration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RegistrationService {

    RegistrationResponseDTO registerVehicle(Registration registration);

    RegistrationResponseDTO getRegistrationById(Long id);

    RegistrationResponseDTO approveRegistration(Long id);

    RegistrationResponseDTO rejectRegistration(
            Long id,
            String reason
    );

    List<RegistrationResponseDTO> getUserRegistrations(Long userId);

    List<RegistrationResponseDTO> getExpiredRegistrations();

    RegistrationResponseDTO getRegistrationByVehicleId(
            Long vehicleId
    );

    RegistrationResponseDTO getRegistrationByRegistrationNumber(
            String registrationNumber
    );

    Page<RegistrationResponseDTO> getUserRegistrations(
            Long userId,
            Pageable pageable
    );
}