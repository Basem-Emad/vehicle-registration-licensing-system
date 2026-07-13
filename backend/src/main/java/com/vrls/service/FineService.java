package com.vrls.service;

import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.dto.response.FineResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FineService {

    FineResponseDTO issueFine(IssueFineRequestDTO dto);

    FineResponseDTO getFineById(Long id);

    List<FineResponseDTO> getUserAllFines(Long userId);

    List<FineResponseDTO> getUserUnpaidFines(Long userId);

    FineResponseDTO payFine(
            Long id,
            String paymentMethod,
            String transactionId
    );

    List<FineResponseDTO> getCurrentUserFines();

    List<FineResponseDTO> getCurrentUserUnpaidFines();

    List<FineResponseDTO> getAllFines();

    List<FineResponseDTO> getFinesByStatus(String status);

    List<FineResponseDTO> getFinesByPaymentStatus(String paymentStatus);

    Page<FineResponseDTO> getUserAllFines(
            Long userId,
            Pageable pageable
    );

    Page<FineResponseDTO> getFinesByPaymentStatus(
            String paymentStatus,
            Pageable pageable
    );

    Page<FineResponseDTO> getFinesByStatus(
            String status,
            Pageable pageable
    );
}