package com.vrls.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class IssueFineRequestDTO {
    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Violation type is required")
    private String violationType;

    private String violationDescription;

    @NotNull(message = "Fine amount is required")
    @Positive(message = "Fine amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;
}