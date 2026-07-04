package com.vrls.service;

import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.dto.response.FineResponseDTO;
import java.util.List;

public interface FineService {
    FineResponseDTO issueFine(IssueFineRequestDTO dto);
    FineResponseDTO getFineById(Long id);
    List<FineResponseDTO> getUserAllFines(Long userId);
    List<FineResponseDTO> getUserUnpaidFines(Long userId);
    FineResponseDTO payFine(Long id, String paymentMethod, String transactionId);
}