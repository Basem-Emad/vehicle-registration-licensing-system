package com.vrls.repository;

import com.vrls.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByUserId(Long userId);

    List<Fine> findByUserIdAndPaymentStatus(Long userId, String paymentStatus);

    List<Fine> findByVehicleId(Long vehicleId);
}