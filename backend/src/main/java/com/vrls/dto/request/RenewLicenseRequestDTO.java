package com.vrls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RenewLicenseRequestDTO {

    @NotBlank(message = "License class is required")
    @Size(max = 20, message = "License class must not exceed 20 characters")
    private String licenseClass;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}