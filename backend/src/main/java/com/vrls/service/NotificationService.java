package com.vrls.service;

import com.vrls.dto.response.NotificationResponseDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface NotificationService {

    Page<NotificationResponseDTO> getCurrentUserNotifications(
            int page,
            int size
    );

    Page<NotificationResponseDTO> getUnreadNotifications(
            int page,
            int size
    );

    Long getUnreadCount();

    NotificationResponseDTO getNotificationById(
            Long notificationId
    );

    void markAsRead(
            Long notificationId
    );

    void markAllAsRead();

    void deleteNotification(
            Long notificationId
    );

    void createNotification(
            Long userId,
            String title,
            String message,
            String type
    );
}