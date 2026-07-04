package com.vrls.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Fine extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @Column(name = "amount", nullable = false)
//    private BigDecimal amount;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Fine number is required")
    @Size(max = 50, message = "Fine number must not exceed 50 characters")
    @Column(name = "fine_number", unique = true, nullable = false, length = 50)
    private String fineNumber;

    @NotBlank(message = "Violation type is required")
    @Size(max = 100, message = "Violation type must not exceed 100 characters")
    @Column(name = "violation_type", nullable = false, length = 100)
    private String violationType;

    @Size(max = 500, message = "Violation description must not exceed 500 characters")
    @Column(name = "violation_description", length = 500)
    private String violationDescription;

    @NotNull(message = "Violation date is required")
    @Column(name = "violation_date", nullable = false)
    private LocalDate violationDate;

    @Size(max = 255, message = "Violation location must not exceed 255 characters")
    @Column(name = "violation_location", length = 255)
    private String violationLocation;

    @NotNull(message = "Fine amount is required")
    @PositiveOrZero(message = "Fine amount must be zero or positive")
    @Column(name = "fine_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal fineAmount;

    @PositiveOrZero(message = "Penalty amount must be zero or positive")
    @Column(name = "penalty_amount", precision = 10, scale = 2)
    private BigDecimal penaltyAmount;

    @PositiveOrZero(message = "Total amount must be zero or positive")
    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @NotBlank(message = "Status is required")
    @Size(max = 50)
    @Builder.Default
    @Column(length = 50, nullable = false)
    private String status = "ISSUED";

    @NotBlank(message = "Payment status is required")
    @Size(max = 50)
    @Builder.Default
    @Column(name = "payment_status", length = 50, nullable = false)
    private String paymentStatus = "UNPAID";

    @Size(max = 50)
    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "payment_date")
    private LocalDateTime paymentDate;

    @Size(max = 100)
    @Column(name = "transaction_id", length = 100)
    private String transactionId;

    @NotNull(message = "Due date is required")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @NotNull(message = "Issuing authority/officer is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_by", nullable = false)
    private User issuedBy;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Fine fine = (Fine) o;
        return id != null && id.equals(fine.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Fine{" +
                "id=" + id +
                ", fineNumber='" + fineNumber + '\'' +
                ", violationType='" + violationType + '\'' +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}