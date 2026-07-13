package com.vrls.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

@Data
public class ScheduleInspectionRequestDTO {

    @NotNull(message = "Vehicle ID is required")
    @Positive(message = "Vehicle ID must be greater than 0")
    private Long vehicleId;

    @NotBlank(message = "Inspection type is required")
    @Size(max = 50, message = "Inspection type must not exceed 50 characters")
    private String inspectionType;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;
}