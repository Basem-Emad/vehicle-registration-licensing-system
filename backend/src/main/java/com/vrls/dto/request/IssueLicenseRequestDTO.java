package com.vrls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IssueLicenseRequestDTO {

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be greater than 0")
    private Long userId;

    @NotBlank(message = "License class is required")
    @Size(max = 50, message = "License class must not exceed 50 characters")
    private String licenseClass;

    @NotBlank(message = "License type is required")
    @Size(max = 50, message = "License type must not exceed 50 characters")
    private String licenseType;
}