package com.vrls.controller;

import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.dto.response.ApiResponseDTO;
import com.vrls.dto.response.FineResponseDTO;
import com.vrls.service.FineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@Tag(
        name = "Fines",
        description = "Traffic fines management APIs"
)
@RestController
@RequestMapping("/fines")
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;

    @Operation(
            summary = "Issue traffic fine",
            description = "Create a new traffic fine."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Fine issued successfully"),
            @ApiResponse(responseCode = "404", description = "Vehicle/User not found")
    })
    @PostMapping("/issue")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<ApiResponseDTO<FineResponseDTO>> issueFine(@Valid @RequestBody IssueFineRequestDTO dto) {
        FineResponseDTO response = fineService.issueFine(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Fine issued successfully", response));
    }

    @Operation(
            summary = "Get fine",
            description = "Retrieve fine by ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fine retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Fine not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponseDTO<FineResponseDTO>> getFine(@PathVariable Long id) {
        FineResponseDTO response = fineService.getFineById(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Fine retrieved successfully", response));
    }

    @Operation(
            summary = "Get user fines",
            description = "Retrieve all fines for a user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User fines retrieved")
    })
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'OFFICER')")
    public ResponseEntity<ApiResponseDTO<List<FineResponseDTO>>> getUserFines(@PathVariable Long userId) {
        List<FineResponseDTO> response = fineService.getUserAllFines(userId);
        return ResponseEntity.ok(ApiResponseDTO.success("User fines retrieved successfully", response));
    }

    @Operation(
            summary = "Get unpaid fines",
            description = "Retrieve unpaid fines for a user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unpaid fines retrieved")
    })
    @GetMapping("/user/{userId}/unpaid")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<FineResponseDTO>>> getUserUnpaidFines(@PathVariable Long userId) {
        List<FineResponseDTO> response = fineService.getUserUnpaidFines(userId);
        return ResponseEntity.ok(ApiResponseDTO.success("User unpaid fines retrieved successfully", response));
    }

    @Operation(
            summary = "Pay fine",
            description = "Pay an issued traffic fine."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fine paid successfully"),
            @ApiResponse(responseCode = "400", description = "Fine already paid")
    })
    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponseDTO<FineResponseDTO>> payFine(
            @PathVariable Long id,
            @RequestParam String paymentMethod,
            @RequestParam String transactionId) {
        FineResponseDTO response = fineService.payFine(id, paymentMethod, transactionId);
        return ResponseEntity.ok(ApiResponseDTO.success("Fine paid successfully", response));
    }
}