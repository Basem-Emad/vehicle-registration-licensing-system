package com.vrls.controller;

import com.vrls.dto.response.ApiResponseDTO;
import com.vrls.dto.response.NotificationResponseDTO;
import com.vrls.service.NotificationService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Validated
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<Page<NotificationResponseDTO>>> getMyNotifications(

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number cannot be negative")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size cannot exceed 100")
            int size) {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Notifications retrieved successfully",
                        notificationService.getCurrentUserNotifications(page, size)
                )
        );
    }

    @GetMapping("/unread")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<Page<NotificationResponseDTO>>> getUnreadNotifications(

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page number cannot be negative")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size cannot exceed 100")
            int size) {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Unread notifications retrieved successfully",
                        notificationService.getUnreadNotifications(page, size)
                )
        );
    }

    @GetMapping("/unread/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<Long>> getUnreadCount() {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Unread count retrieved successfully",
                        notificationService.getUnreadCount()
                )
        );
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<String>> markAsRead(
            @PathVariable
            @Positive(message = "Notification id must be greater than 0")
            Long id) {

        notificationService.markAsRead(id);

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Notification marked as read",
                        "Success"
                )
        );
    }

    @PutMapping("/read-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponseDTO<Void>> markAllAsRead() {

        notificationService.markAllAsRead();

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "All notifications marked as read",
                        null
                )
        );
    }
}