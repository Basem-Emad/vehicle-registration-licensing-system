package com.vrls.controller;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.ApiResponseDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import com.vrls.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Vehicles",
        description = "Vehicle registration and management APIs"
)
@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
@Validated
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation(
            summary = "Register a new vehicle",
            description = "Allows an authenticated user to register a new vehicle."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vehicle registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> registerVehicle(
            @Valid @RequestBody VehicleRequestDTO dto) {

        VehicleResponseDTO response = vehicleService.registerVehicle(dto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success(
                        "Vehicle registration initiated successfully",
                        response
                ));
    }

    @Operation(
            summary = "Get vehicle by ID",
            description = "Retrieves vehicle details using the vehicle ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN','INSPECTOR','OFFICER')")
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> getVehicle(

            @PathVariable
            @Positive(message = "Vehicle id must be greater than 0")
            Long id) {

        VehicleResponseDTO response = vehicleService.getVehicleById(id);

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Vehicle retrieved successfully",
                        response
                )
        );
    }

    @Operation(
            summary = "Get current user's vehicles",
            description = "Retrieves all vehicles registered by the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/my/vehicles")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponseDTO<java.util.List<VehicleResponseDTO>>> getMyVehicles() {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "My vehicles retrieved successfully",
                        vehicleService.getCurrentUserVehicles()
                )
        );
    }

    @Operation(
            summary = "Get all vehicles",
            description = "Retrieves all registered vehicles (Admin only)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicles retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<Page<VehicleResponseDTO>>> getAllVehicles(

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number cannot be negative")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size cannot exceed 100")
            int size) {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "All vehicles retrieved successfully",
                        vehicleService.getAllVehicles(page, size)
                )
        );
    }

    @Operation(
            summary = "Approve vehicle registration",
            description = "Allows an administrator to approve a pending vehicle registration."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle approved successfully"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> approveVehicle(

            @PathVariable
            @Positive(message = "Vehicle id must be greater than 0")
            Long id) {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Vehicle approved successfully",
                        vehicleService.updateVehicleStatus(id, "APPROVED")
                )
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> updateVehicle(

            @PathVariable
            @Positive(message = "Vehicle id must be greater than 0")
            Long id,

            @Valid @RequestBody VehicleRequestDTO request) {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Vehicle updated successfully",
                        vehicleService.updateVehicle(id, request)
                )
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<String>> deleteVehicle(

            @PathVariable
            @Positive(message = "Vehicle id must be greater than 0")
            Long id) {

        vehicleService.deleteVehicle(id);

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Vehicle deleted successfully",
                        "Success"
                )
        );
    }

    @Operation(
            summary = "Reject vehicle registration",
            description = "Allows an administrator to reject a pending vehicle registration."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Vehicle rejected successfully"),
            @ApiResponse(responseCode = "404", description = "Vehicle not found"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> rejectVehicle(

            @PathVariable
            @Positive(message = "Vehicle id must be greater than 0")
            Long id) {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Vehicle rejected successfully",
                        vehicleService.updateVehicleStatus(id, "REJECTED")
                )
        );
    }
}