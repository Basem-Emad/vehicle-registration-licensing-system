package com.vrls.controller;

import com.vrls.dto.request.IssueLicenseRequestDTO;
import com.vrls.dto.request.RenewLicenseRequestDTO;
import com.vrls.dto.response.ApiResponseDTO;
import com.vrls.dto.response.LicenseResponseDTO;
import com.vrls.service.LicenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Licenses",
        description = "Driving license management APIs"
)
@RestController
@RequestMapping("/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    @Operation(
            summary = "Renew a driving license",
            description = "Allows the authenticated user to renew their driving license."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "License renewed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "License not found")
    })
    @PostMapping("/renew")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponseDTO<LicenseResponseDTO>> renewLicense(
            @Valid @RequestBody RenewLicenseRequestDTO dto) {

        LicenseResponseDTO response =
                licenseService.renewLicense(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponseDTO.success(
                                "License renewal initiated successfully",
                                response
                        )
                );
    }

    @Operation(
            summary = "Get license by ID",
            description = "Retrieves driving license details using the license ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "License retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "License not found")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN','INSPECTOR')")
    public ResponseEntity<ApiResponseDTO<LicenseResponseDTO>> getLicense(
            @PathVariable Long id) {

        LicenseResponseDTO response =
                licenseService.getLicenseById(id);

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "License retrieved successfully",
                        response
                )
        );
    }

    @Operation(
            summary = "Get expired licenses",
            description = "Retrieves all expired driving licenses."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Expired licenses retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping("/expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<List<LicenseResponseDTO>>> getExpiredLicenses() {

        List<LicenseResponseDTO> response =
                licenseService.getExpiredLicenses();

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Expired licenses retrieved successfully",
                        response
                )
        );
    }

    @Operation(
            summary = "Pay license fee",
            description = "Processes the payment for a driving license."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "License fee paid successfully"),
            @ApiResponse(responseCode = "400", description = "License fee already paid"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "License not found")
    })
    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponseDTO<LicenseResponseDTO>> payLicenseFee(
            @PathVariable Long id,
            @RequestParam String paymentMethod,
            @RequestParam String transactionId) {

        LicenseResponseDTO response =
                licenseService.payLicenseFee(
                        id,
                        paymentMethod,
                        transactionId
                );

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "License fee paid successfully",
                        response
                )
        );
    }

    @Operation(
            summary = "Issue a new driving license",
            description = "Allows an administrator to issue a new driving license."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "License issued successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/issue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<LicenseResponseDTO>> issueLicense(
            @Valid @RequestBody IssueLicenseRequestDTO dto) {

        LicenseResponseDTO response =
                licenseService.issueLicense(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ApiResponseDTO.success(
                                "License issued successfully",
                                response
                        )
                );
    }
}