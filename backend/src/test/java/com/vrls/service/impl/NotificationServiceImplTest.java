package com.vrls.service.impl;

import com.vrls.dto.response.NotificationResponseDTO;
import com.vrls.entity.Notification;
import com.vrls.entity.User;
import com.vrls.exception.BadRequestException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.NotificationRepository;
import com.vrls.repository.UserRepository;
import com.vrls.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private NotificationServiceImpl notificationService;


    @Test
    void shouldGetCurrentUserNotificationsSuccessfully() {

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Notification notification = Notification.builder()
                .id(1L)
                .user(user)
                .title("Welcome")
                .message("Welcome to VRLS")
                .type("INFO")
                .isRead(false)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);

        when(notificationRepository.findByUserOrderByCreatedAtDesc(
                eq(user), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(notification)));

        Page<NotificationResponseDTO> response =
                notificationService.getCurrentUserNotifications(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("Welcome", response.getContent().get(0).getTitle());

        verify(userService).getCurrentUser();
        verify(notificationRepository)
                .findByUserOrderByCreatedAtDesc(eq(user), any(Pageable.class));
    }

    @Test
    void shouldGetUnreadNotificationsSuccessfully() {

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Notification notification = Notification.builder()
                .id(1L)
                .user(user)
                .title("Fine Issued")
                .message("You have a new fine")
                .type("WARNING")
                .isRead(false)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);

        when(notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(
                eq(user), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(notification)));

        Page<NotificationResponseDTO> response =
                notificationService.getUnreadNotifications(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertFalse(response.getContent().get(0).getIsRead());

        verify(userService).getCurrentUser();
        verify(notificationRepository)
                .findByUserAndIsReadFalseOrderByCreatedAtDesc(eq(user), any(Pageable.class));
    }

    @Test
    void shouldGetUnreadCountSuccessfully() {

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.countByUserAndIsReadFalse(user))
                .thenReturn(3L);

        Long response = notificationService.getUnreadCount();

        assertEquals(3L, response);

        verify(userService).getCurrentUser();
        verify(notificationRepository).countByUserAndIsReadFalse(user);
    }

    @Test
    void shouldGetNotificationByIdSuccessfully() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .username("basem")
                .build();

        Notification notification = Notification.builder()
                .id(notificationId)
                .user(user)
                .title("Fine Issued")
                .message("You have a new fine")
                .type("WARNING")
                .isRead(false)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.of(notification));

        NotificationResponseDTO response =
                notificationService.getNotificationById(notificationId);

        assertNotNull(response);
        assertEquals("Fine Issued", response.getTitle());

        verify(notificationRepository).findByIdAndUser(notificationId, user);
    }

    @Test
    void shouldThrowResourceNotFoundWhenNotificationDoesNotExist() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.getNotificationById(notificationId)
        );
    }

    @Test
    void shouldMarkAsReadSuccessfully() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        Notification notification = Notification.builder()
                .id(notificationId)
                .user(user)
                .title("Fine Issued")
                .message("You have a new fine")
                .type("WARNING")
                .isRead(false)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(notificationId);

        assertTrue(notification.getIsRead());

        verify(notificationRepository).save(notification);
    }

    @Test
    void shouldNotSaveWhenNotificationAlreadyMarkedAsRead() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        Notification notification = Notification.builder()
                .id(notificationId)
                .user(user)
                .title("Fine Issued")
                .isRead(true)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(notificationId);

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundWhenMarkingUnknownNotificationAsRead() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.markAsRead(notificationId)
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldMarkAllNotificationsAsReadSuccessfully() {

        User user = User.builder()
                .id(1L)
                .build();

        Notification first = Notification.builder()
                .id(1L)
                .user(user)
                .isRead(false)
                .build();

        Notification second = Notification.builder()
                .id(2L)
                .user(user)
                .isRead(false)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByUserAndIsReadFalse(user))
                .thenReturn(List.of(first, second));

        notificationService.markAllAsRead();

        assertTrue(first.getIsRead());
        assertTrue(second.getIsRead());

        verify(notificationRepository).saveAll(List.of(first, second));
    }

    @Test
    void shouldDoNothingWhenMarkingAllAsReadWithNoUnreadNotifications() {

        User user = User.builder()
                .id(1L)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByUserAndIsReadFalse(user))
                .thenReturn(List.of());

        notificationService.markAllAsRead();

        verify(notificationRepository, never()).saveAll(anyList());
    }

    @Test
    void shouldCreateNotificationSuccessfully() {

        Long userId = 1L;

        User user = User.builder()
                .id(userId)
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        notificationService.createNotification(
                userId, "Vehicle Approved", "Your vehicle was approved", "SUCCESS");

        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void shouldThrowResourceNotFoundWhenCreatingNotificationForUnknownUser() {

        Long userId = 1L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.createNotification(
                        userId, "Title", "Message", "INFO")
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenCreatingNotificationWithBlankTitle() {

        Long userId = 1L;

        User user = User.builder()
                .id(userId)
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        assertThrows(
                BadRequestException.class,
                () -> notificationService.createNotification(
                        userId, "", "Message", "INFO")
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldThrowBadRequestWhenCreatingNotificationWithBlankMessage() {

        Long userId = 1L;

        User user = User.builder()
                .id(userId)
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        assertThrows(
                BadRequestException.class,
                () -> notificationService.createNotification(
                        userId, "Title", "", "INFO")
        );

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void shouldDeleteNotificationSuccessfully() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        Notification notification = Notification.builder()
                .id(notificationId)
                .user(user)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.of(notification));

        notificationService.deleteNotification(notificationId);

        verify(notificationRepository).delete(notification);
    }

    @Test
    void shouldThrowResourceNotFoundWhenDeletingUnknownNotification() {

        Long notificationId = 1L;

        User user = User.builder()
                .id(1L)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(notificationRepository.findByIdAndUser(notificationId, user))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> notificationService.deleteNotification(notificationId)
        );

        verify(notificationRepository, never()).delete(any());
    }
}
