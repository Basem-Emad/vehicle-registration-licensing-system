package com.vrls.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class InspectionResponseDTO {
    private Long id;
    private Long vehicleId;
    private String inspectorName;
    private LocalDate inspectionDate;
    private String status;
    private String remarks;
    private String brakesCondition;
    private String tiresCondition;
    private String lightsCondition;
    private BigDecimal emissionLevel;
    private LocalDate nextInspectionDate;
}