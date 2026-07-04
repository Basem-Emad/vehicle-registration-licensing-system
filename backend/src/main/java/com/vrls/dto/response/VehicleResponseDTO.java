package com.vrls.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponseDTO {
    private Long id;
    private String vin;
    private String make;
    private String model;
    private Integer year;
    private String color;
    private String fuelType;
    private String transmission;
    private String engineCapacity;
    private String chassisNumber;
    private String vehicleType;
    private String status;
    private Long ownerId;
    private String ownerName;
}