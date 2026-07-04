package com.vrls.controller;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.dto.response.ApiResponseDTO;
import com.vrls.dto.response.VehicleResponseDTO;
import com.vrls.service.impl.VehicleServiceImpl;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;


@Tag(
        name = "Vehicles",
        description = "Vehicle registration and management APIs")

@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleServiceImpl vehicleService;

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
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> registerVehicle(@Valid @RequestBody VehicleRequestDTO dto) {
        VehicleResponseDTO response = vehicleService.registerVehicle(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Vehicle registration initiated successfully", response));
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
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'INSPECTOR', 'OFFICER')")
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> getVehicle(@PathVariable Long id) {
        VehicleResponseDTO response = vehicleService.getVehicleById(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Vehicle retrieved successfully", response));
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
    public ResponseEntity<ApiResponseDTO<List<VehicleResponseDTO>>> getMyVehicles() {
        List<VehicleResponseDTO> response = vehicleService.getCurrentUserVehicles();
        return ResponseEntity.ok(ApiResponseDTO.success("My vehicles retrieved successfully", response));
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
    public ResponseEntity<ApiResponseDTO<VehicleResponseDTO>> approveVehicle(@PathVariable Long id) {
        VehicleResponseDTO response = vehicleService.updateVehicleStatus(id, "APPROVED");
        return ResponseEntity.ok(ApiResponseDTO.success("Vehicle approved successfully", response));
    }
}