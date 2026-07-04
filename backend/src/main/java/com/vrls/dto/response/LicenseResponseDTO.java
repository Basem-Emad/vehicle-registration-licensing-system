package com.vrls.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class LicenseResponseDTO {
    private Long id;
    private Long userId;

    private String licenseNumber;
    private String licenseClass;
    private String status;

    private LocalDate issueDate;
    private LocalDate expiryDate;

    private boolean feePaid;


}