package com.vrls.service.impl;

import com.vrls.dto.response.NotificationResponseDTO;
import com.vrls.entity.Notification;
import com.vrls.entity.User;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.NotificationRepository;
import com.vrls.repository.UserRepository;
import com.vrls.service.NotificationService;
import com.vrls.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponseDTO> getCurrentUserNotifications(
            int page,
            int size) {

        User user = userService.getCurrentUser();

        Pageable pageable = PageRequest.of(page, size);

        return notificationRepository
                .findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationResponseDTO> getUnreadNotifications(
            int page,
            int size) {

        User user = userService.getCurrentUser();

        Pageable pageable = PageRequest.of(page, size);

        return notificationRepository
                .findByUserAndIsReadFalseOrderByCreatedAtDesc(user, pageable)
                .map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getUnreadCount() {

        User user = userService.getCurrentUser();

        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    @Override
    public void markAsRead(Long notificationId) {

        User user = userService.getCurrentUser();

        Notification notification = notificationRepository
                .findByIdAndUser(notificationId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found with id: " + notificationId));

        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }

    @Override
    public void markAllAsRead() {

        User user = userService.getCurrentUser();

        List<Notification> notifications =
                notificationRepository.findByUserAndIsReadFalse(user);

        if (notifications.isEmpty()) {
            return;
        }
        notifications.forEach(notification ->
                notification.setIsRead(true)
        );

        notificationRepository.saveAll(notifications);
    }

    @Override
    public void createNotification(
            Long userId,
            String title,
            String message,
            String type) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + userId));

        if (title == null || title.isBlank()) {
            throw new BadRequestException("Notification title cannot be empty");
        }

        if (message == null || message.isBlank()) {
            throw new BadRequestException("Notification message cannot be empty");
        }

        Notification notification = Notification.builder()
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .user(user)
                .build();

        notificationRepository.save(notification);
    }

    private NotificationResponseDTO mapToDTO(Notification notification) {

        return NotificationResponseDTO.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationResponseDTO getNotificationById(Long notificationId) {

        User user = userService.getCurrentUser();

        Notification notification = notificationRepository
                .findByIdAndUser(notificationId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found with id: " + notificationId));

        return mapToDTO(notification);
    }

    @Override
    public void deleteNotification(Long notificationId) {

        User user = userService.getCurrentUser();

        Notification notification = notificationRepository
                .findByIdAndUser(notificationId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found with id: " + notificationId));

        notificationRepository.delete(notification);
    }
}