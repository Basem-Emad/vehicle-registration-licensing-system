package com.vrls.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "inspections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inspection extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Vehicle is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @NotNull(message = "User (Owner) is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Size(max = 50, message = "Inspection number must not exceed 50 characters")
    @Column(name = "inspection_number", unique = true, length = 50)
    private String inspectionNumber;

    @NotBlank(message = "Inspection type is required")
    @Size(max = 50, message = "Inspection type must not exceed 50 characters")
    @Column(name = "inspection_type", nullable = false, length = 50)
    private String inspectionType;

    @Column(name = "inspection_date")
    private LocalDate inspectionDate;

    @Column(name = "appointment_date")
    private LocalDate appointmentDate;

    @Column(name = "appointment_time")
    private LocalTime appointmentTime;

    @Size(max = 255, message = "Location must not exceed 255 characters")
    @Column(name = "inspection_location", length = 255)
    private String inspectionLocation;

    @NotBlank(message = "Status is required")
    @Size(max = 50)
    @Builder.Default
    @Column(nullable = false, length = 50)
    private String status = "SCHEDULED";

    @Size(max = 50)
    @Column(name = "pass_status", length = 50)
    private String passStatus;

    @Column(name = "result")
    private Boolean result;

    @PositiveOrZero(message = "Mileage must be zero or positive")
    @Column(name = "mileage")
    private Integer mileage;

    @Size(max = 100)
    @Column(name = "engine_condition", length = 100)
    private String engineCondition;

    @Size(max = 100)
    @Column(name = "body_condition", length = 100)
    private String bodyCondition;

    @Size(max = 100)
    @Column(name = "interior_condition", length = 100)
    private String interiorCondition;

    @Size(max = 100)
    @Column(name = "electrical_system", length = 100)
    private String electricalSystem;

    @Size(max = 100)
    @Column(name = "brakes_condition", length = 100)
    private String brakesCondition;

    @Size(max = 100)
    @Column(name = "tire_condition", length = 100)
    private String tireCondition;

    @Size(max = 100)
    @Column(name = "lights_condition", length = 100)
    private String lightsCondition;

    @Digits(integer = 3, fraction = 2, message = "Emission level format must be up to 5 digits total with 2 decimal places")
    @Column(name = "emission_level", precision = 5, scale = 2)
    private BigDecimal emissionLevel;

    @Size(max = 500)
    @Column(name = "notes", length = 500)
    private String remarks;

    @NotNull(message = "Inspector is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspector_id", nullable = false)
    private User inspector;

    @Size(max = 100)
    @Column(name = "certification_number", length = 100)
    private String certificationNumber;

    @Column(name = "next_inspection_date")
    private LocalDate nextInspectionDate;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Inspection that = (Inspection) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Inspection{" +
                "id=" + id +
                ", inspectionNumber='" + inspectionNumber + '\'' +
                ", inspectionType='" + inspectionType + '\'' +
                ", status='" + status + '\'' +
                ", passStatus='" + passStatus + '\'' +
                '}';
    }
}