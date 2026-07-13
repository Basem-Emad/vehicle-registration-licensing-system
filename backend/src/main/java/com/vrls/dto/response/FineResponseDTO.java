package com.vrls.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FineResponseDTO {
    private Long id;
    private String fineNumber;
    private String violationType;
    private String violationDescription;
    private BigDecimal amount;
    private String paymentStatus;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private String transactionId;
    private LocalDate dueDate;
    private Long vehicleId;
    private Long userId;
    private String issuedByUsername;
}