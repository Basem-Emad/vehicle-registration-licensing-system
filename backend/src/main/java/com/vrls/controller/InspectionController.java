package com.vrls.controller;

import com.vrls.dto.request.ScheduleInspectionRequestDTO;
import com.vrls.dto.request.CompleteInspectionRequestDTO;
import com.vrls.dto.response.ApiResponseDTO;
import com.vrls.dto.response.InspectionResponseDTO;
import com.vrls.service.InspectionService;
import io.swagger.v3.oas.annotations.Operation;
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
        name = "Inspections",
        description = "Vehicle inspection APIs"
)
@RestController
@RequestMapping("/inspections")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionService inspectionService;

    @Operation(
            summary = "Schedule vehicle inspection",
            description = "Schedule a new inspection appointment for a vehicle."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Inspection scheduled successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized")
    })
    @PostMapping("/schedule")
    @PreAuthorize("hasRole('INSPECTOR')")
    public ResponseEntity<ApiResponseDTO<InspectionResponseDTO>> scheduleInspection(@Valid @RequestBody ScheduleInspectionRequestDTO dto) {
        InspectionResponseDTO response = inspectionService.scheduleInspection(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDTO.success("Inspection scheduled successfully", response));
    }

    @Operation(
            summary = "Get inspection by ID",
            description = "Retrieve inspection details using its ID."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Inspection retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Inspection not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'INSPECTOR')")
    public ResponseEntity<ApiResponseDTO<InspectionResponseDTO>> getInspection(
            @PathVariable Long id) {
        InspectionResponseDTO response = inspectionService.getInspectionById(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Inspection retrieved successfully", response));
    }

    @Operation(
            summary = "Get vehicle inspection history",
            description = "Retrieve all inspections for a specific vehicle."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Inspection history retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Vehicle not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized")
    })
    @GetMapping("/vehicle/{vehicleId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'INSPECTOR')")
    public ResponseEntity<ApiResponseDTO<List<InspectionResponseDTO>>> getVehicleInspections(@PathVariable Long vehicleId) {
        List<InspectionResponseDTO> response = inspectionService.getVehicleInspections(vehicleId);
        return ResponseEntity.ok(ApiResponseDTO.success("Vehicle inspections retrieved successfully", response));
    }

    @Operation(
            summary = "Complete vehicle inspection",
            description = "Record the inspection result and mark it as passed or failed."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Inspection completed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid inspection result"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Inspection not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized")
    })
    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('INSPECTOR')")
    public ResponseEntity<ApiResponseDTO<InspectionResponseDTO>> completeInspection(
            @PathVariable Long id,
            @Valid @RequestBody CompleteInspectionRequestDTO dto) {
        InspectionResponseDTO response = inspectionService.completeInspection(id, dto);
        return ResponseEntity.ok(ApiResponseDTO.success("Inspection completed successfully", response));
    }
}