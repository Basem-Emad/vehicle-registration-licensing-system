package com.vrls.service.impl;

import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.dto.response.FineResponseDTO;
import com.vrls.entity.Fine;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.FineRepository;
import com.vrls.repository.VehicleRepository;
import com.vrls.service.FineService;
import com.vrls.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class FineServiceImpl implements FineService {

    private final FineRepository fineRepository;
    private final VehicleRepository vehicleRepository;
    private final UserService userService;

    @Override
    @Transactional
    public FineResponseDTO issueFine(IssueFineRequestDTO dto) {
        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        User targetUser = userService.getUserById(dto.getUserId());
        User officer = userService.getCurrentUser();

        Fine fine = Fine.builder()
                .vehicle(vehicle)
                .user(targetUser)
                .fineNumber("FINE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .violationType(dto.getViolationType())
                .violationDescription(dto.getViolationDescription())
                .violationDate(LocalDate.now())
                .fineAmount(dto.getAmount())
                .totalAmount(dto.getAmount())
                .paymentStatus("UNPAID")
                .dueDate(dto.getDueDate())
                .issuedBy(officer)
                .build();

        return mapToResponseDTO(fineRepository.save(fine));
    }

    @Override
    @Transactional(readOnly = true)
    public FineResponseDTO getFineById(Long id) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found with id: " + id));
        return mapToResponseDTO(fine);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getUserAllFines(Long userId) {
        return fineRepository.findByUserId(userId).stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getUserUnpaidFines(Long userId) {
        return fineRepository.findByUserIdAndPaymentStatus(userId, "UNPAID").stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FineResponseDTO payFine(Long id, String paymentMethod, String transactionId) {
        Fine fine = fineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found"));

        if ("PAID".equals(fine.getPaymentStatus())) {
            throw new BadRequestException("This fine has already been paid");
        }

        fine.setPaymentStatus("PAID");
        fine.setPaymentMethod(paymentMethod);
        fine.setTransactionId(transactionId);
        fine.setPaymentDate(LocalDateTime.now());

        return mapToResponseDTO(fineRepository.save(fine));
    }

    private FineResponseDTO mapToResponseDTO(Fine fine) {
        return FineResponseDTO.builder()
                .id(fine.getId())
                .fineNumber(fine.getFineNumber())
                .violationType(fine.getViolationType())
                .violationDescription(fine.getViolationDescription())
                .amount(fine.getFineAmount())
                .paymentStatus(fine.getPaymentStatus())
                .paymentMethod(fine.getPaymentMethod())
                .paymentDate(fine.getPaymentDate())
                .transactionId(fine.getTransactionId())
                .dueDate(fine.getDueDate())
                .vehicleId(fine.getVehicle() != null ? fine.getVehicle().getId() : null)
                .userId(fine.getUser().getId())
                .issuedByUsername(fine.getIssuedBy().getUsername())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getCurrentUserFines() {

        User currentUser = userService.getCurrentUser();

        return fineRepository.findByUserId(currentUser.getId())
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getCurrentUserUnpaidFines() {

        User currentUser = userService.getCurrentUser();

        return fineRepository.findByUserIdAndPaymentStatus(
                        currentUser.getId(),
                        "UNPAID")
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getAllFines() {

        return fineRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getFinesByStatus(String status) {

        return fineRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FineResponseDTO> getFinesByPaymentStatus(String paymentStatus) {

        return fineRepository.findByPaymentStatus(paymentStatus)
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineResponseDTO> getUserAllFines(
            Long userId,
            Pageable pageable) {

        return fineRepository.findByUserId(userId, pageable)
                .map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineResponseDTO> getFinesByPaymentStatus(
            String paymentStatus,
            Pageable pageable) {

        return fineRepository.findByPaymentStatus(paymentStatus, pageable)
                .map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FineResponseDTO> getFinesByStatus(
            String status,
            Pageable pageable) {

        return fineRepository.findByStatus(status, pageable)
                .map(this::mapToResponseDTO);
    }


}