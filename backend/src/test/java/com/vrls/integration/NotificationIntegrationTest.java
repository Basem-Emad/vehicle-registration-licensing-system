package com.vrls.integration;

import com.vrls.entity.Notification;
import com.vrls.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class NotificationIntegrationTest extends BaseIntegrationTest {

    private String token;
    private User user;

    @BeforeEach
    void setUp() throws Exception {
        token = loginAsUser();
        user = userRepository.findByUsername(USERNAME).orElseThrow();
    }

    @Test
    void shouldReturnCurrentUserNotifications() throws Exception {

        createNotification(user, "Welcome", "Welcome to VRLS", "INFO", false);

        getJsonWithToken("/notifications", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Notifications retrieved successfully")))
                .andExpect(jsonPath("$.data.content.length()", is(1)))
                .andExpect(jsonPath("$.data.content[0].title",
                        is("Welcome")));
    }

    @Test
    void shouldReturnEmptyNotificationList() throws Exception {

        getJsonWithToken("/notifications", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()", is(0)));
    }

    @Test
    void shouldFailGetNotificationsWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/notifications"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnreadNotifications() throws Exception {

        createNotification(user, "Fine Issued", "You have a new fine", "WARNING", false);
        createNotification(user, "Fine Paid", "Your fine was paid", "SUCCESS", true);

        getJsonWithToken("/notifications/unread", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Unread notifications retrieved successfully")))
                .andExpect(jsonPath("$.data.content.length()", is(1)))
                .andExpect(jsonPath("$.data.content[0].title",
                        is("Fine Issued")));
    }

    @Test
    void shouldFailGetUnreadNotificationsWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/notifications/unread"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnreadCount() throws Exception {

        createNotification(user, "Fine Issued", "You have a new fine", "WARNING", false);
        createNotification(user, "Vehicle Approved", "Your vehicle was approved", "SUCCESS", false);
        createNotification(user, "Fine Paid", "Your fine was paid", "SUCCESS", true);

        getJsonWithToken("/notifications/unread/count", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Unread count retrieved successfully")))
                .andExpect(jsonPath("$.data", is(2)));
    }

    @Test
    void shouldFailGetUnreadCountWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/notifications/unread/count"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldMarkNotificationAsReadSuccessfully() throws Exception {

        Notification notification =
                createNotification(user, "Fine Issued", "You have a new fine", "WARNING", false);

        putJsonWithToken("/notifications/" + notification.getId() + "/read", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Notification marked as read")));

        Notification updated = notificationRepository.findById(notification.getId())
                .orElseThrow();

        assertTrue(updated.getIsRead());
    }

    @Test
    void shouldReturn404WhenMarkingUnknownNotificationAsRead() throws Exception {

        putJsonWithToken("/notifications/999999/read", token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenMarkingAnotherUsersNotificationAsRead() throws Exception {

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseGet(this::createOfficerUser);

        Notification notification =
                createNotification(officer, "Officer notice", "Internal notice", "INFO", false);

        putJsonWithToken("/notifications/" + notification.getId() + "/read", token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailMarkAsReadWithoutAuthentication() throws Exception {

        Notification notification =
                createNotification(user, "Fine Issued", "You have a new fine", "WARNING", false);

        mockMvc.perform(put("/notifications/" + notification.getId() + "/read"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldMarkAllNotificationsAsReadSuccessfully() throws Exception {

        createNotification(user, "Fine Issued", "You have a new fine", "WARNING", false);
        createNotification(user, "Vehicle Approved", "Your vehicle was approved", "SUCCESS", false);

        putJsonWithToken("/notifications/read-all", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("All notifications marked as read")));

        assertEquals(0, notificationRepository.findByUserAndIsReadFalse(user).size());
    }

    @Test
    void shouldFailMarkAllAsReadWithoutAuthentication() throws Exception {

        mockMvc.perform(put("/notifications/read-all"))
                .andExpect(status().isUnauthorized());
    }
}
