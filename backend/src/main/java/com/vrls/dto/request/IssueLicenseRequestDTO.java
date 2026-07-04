package com.vrls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class IssueLicenseRequestDTO {

    @NotNull
    private Long userId;

    @NotBlank
    private String licenseClass;

    @NotBlank
    private String licenseType;
}