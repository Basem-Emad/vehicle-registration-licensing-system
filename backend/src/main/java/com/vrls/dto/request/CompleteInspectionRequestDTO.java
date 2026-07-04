package com.vrls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class CompleteInspectionRequestDTO {

    @NotNull(message = "Inspection status result (passed/failed) is required")
    private Boolean isPassed;

    @NotBlank(message = "Brakes condition is required")
    @Size(max = 100, message = "Brakes condition description must not exceed 100 characters")
    private String brakesCondition;

    @NotBlank(message = "Tires condition is required")
    @Size(max = 100, message = "Tires condition description must not exceed 100 characters")
    private String tiresCondition;

    @NotBlank(message = "Lights condition is required")
    @Size(max = 100, message = "Lights condition description must not exceed 100 characters")
    private String lightsCondition;

    @NotNull(message = "Emission level is required")
    @Digits(integer = 3, fraction = 2, message = "Emission level format must be up to 5 digits total with 2 decimal places")
    private BigDecimal emissionLevel;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String remarks;
}