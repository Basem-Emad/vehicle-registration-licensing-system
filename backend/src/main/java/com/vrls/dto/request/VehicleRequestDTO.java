package com.vrls.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VehicleRequestDTO {

    @NotBlank(message = "VIN (Vehicle Identification Number) is required")
    @Size(max = 50, message = "VIN must not exceed 50 characters")
    private String vin;

    @NotBlank(message = "Make is required")
    @Size(max = 100, message = "Make must not exceed 100 characters")
    private String make;

    @NotBlank(message = "Model is required")
    @Size(max = 100, message = "Model must not exceed 100 characters")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be valid")
    private Integer year;

    @Size(max = 50, message = "Color must not exceed 50 characters")
    private String color;

    @Size(max = 50, message = "Fuel type must not exceed 50 characters")
    private String fuelType;

    @Size(max = 50, message = "Transmission must not exceed 50 characters")
    private String transmission;

    @Size(max = 50, message = "Engine capacity must not exceed 50 characters")
    private String engineCapacity;

    @Size(max = 50, message = "Chassis number must not exceed 50 characters")
    private String chassisNumber;

    @NotBlank(message = "Vehicle type is required")
    @Size(max = 50, message = "Vehicle type must not exceed 50 characters")
    private String vehicleType;
}