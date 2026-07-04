package com.vrls.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class RegistrationResponseDTO {
    private Long id;
    private String registrationNumber;
    private String status;
    private LocalDate registrationDate;
    private LocalDate expiryDate;
    private Long vehicleId;
}