package com.vrls.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "licenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class License extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "License number is required")
    @Size(max = 50, message = "License number must not exceed 50 characters")
    @Column(name = "license_number", unique = true, nullable = false, length = 50)
    private String licenseNumber;

    @NotBlank(message = "License class is required")
    @Size(max = 20, message = "License class must not exceed 20 characters")
    @Column(name = "license_class", nullable = false, length = 20)
    private String licenseClass;

    @NotNull(message = "Issue date is required")
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @NotNull(message = "Expiry date is required")
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "renewal_date")
    private LocalDate renewalDate;

    @NotBlank(message = "Status is required")
    @Size(max = 50)
    @Builder.Default
    @Column(nullable = false, length = 50)
    private String status = "PENDING";

    @NotBlank(message = "License type is required")
    @Size(max = 50)
    @Column(name = "license_type", nullable = false, length = 50)
    private String licenseType;

    @Size(max = 255)
    @Column(length = 255)
    private String restrictions;

    @NotNull
    @Builder.Default
    @Column(name = "medical_certification_required", nullable = false)
    private Boolean medicalCertificationRequired = false;

    @Column(name = "medical_certification_expiry")
    private LocalDate medicalCertificationExpiry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_by", nullable = false)
    private User issuedBy;

    @NotNull(message = "Fee amount is required")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal feeAmount;

    @NotNull
    @Builder.Default
    @Column(name = "fee_paid", nullable = false)
    private Boolean feePaid = false;

    @Size(max = 50)
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Size(max = 100)
    @Column(name = "transaction_id", length = 100)
    private String transactionId;

    @Size(max = 500)
    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "rejection_date")
    private LocalDateTime rejectionDate;

    @Size(max = 500)
    @Column(length = 500)
    private String notes;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        License license = (License) o;
        return id != null && id.equals(license.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "License{" +
                "id=" + id +
                ", licenseNumber='" + licenseNumber + '\'' +
                ", licenseClass='" + licenseClass + '\'' +
                ", status='" + status + '\'' +
                ", feePaid=" + feePaid +
                '}';
    }
}