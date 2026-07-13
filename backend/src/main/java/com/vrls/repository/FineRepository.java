package com.vrls.repository;

import com.vrls.entity.Fine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByUserId(Long userId);

    List<Fine> findByUserIdAndPaymentStatus(Long userId, String paymentStatus);

    List<Fine> findByVehicleId(Long vehicleId);

    List<Fine> findByUserIdAndStatus(Long userId, String status);

    Optional<Fine> findByFineNumber(String fineNumber);

    boolean existsByFineNumber(String fineNumber);

    boolean existsByTransactionId(String transactionId);

    List<Fine> findByStatus(String status);

    List<Fine> findByPaymentStatus(String paymentStatus);

    Page<Fine> findByUserId(Long userId, Pageable pageable);

    Page<Fine> findByPaymentStatus(String paymentStatus, Pageable pageable);

    Page<Fine> findByStatus(String status, Pageable pageable);
}