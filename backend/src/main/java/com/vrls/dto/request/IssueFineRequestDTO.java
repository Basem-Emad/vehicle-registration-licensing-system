package com.vrls.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class IssueFineRequestDTO {

    @NotNull(message = "Vehicle ID is required")
    @Positive(message = "Vehicle ID must be greater than 0")
    private Long vehicleId;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be greater than 0")
    private Long userId;

    @NotBlank(message = "Violation type is required")
    @Size(max = 100, message = "Violation type must not exceed 100 characters")
    private String violationType;

    @Size(max = 500, message = "Violation description must not exceed 500 characters")
    private String violationDescription;

    @NotNull(message = "Fine amount is required")
    @Positive(message = "Fine amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Due date is required")
    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;
}