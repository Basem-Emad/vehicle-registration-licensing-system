package com.vrls.integration;

import com.vrls.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserIntegrationTest extends BaseIntegrationTest {

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = loginAsUser();
    }

    @Test
    void shouldReturnAllUsersForAdmin() throws Exception {

        String adminToken = loginAsAdmin();

        getJsonWithToken("/users", adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Users retrieved successfully")))
                .andExpect(jsonPath("$.data.content.length()", is(2)));
    }

    @Test
    void shouldReturn403WhenNonAdminRequestsAllUsers() throws Exception {

        getJsonWithToken("/users", token)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailGetAllUsersWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnCurrentUserProfile() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        getJsonWithToken("/users/me", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Profile retrieved successfully")))
                .andExpect(jsonPath("$.data.id",
                        is(user.getId().intValue())))
                .andExpect(jsonPath("$.data.username",
                        is(USERNAME)))
                .andExpect(jsonPath("$.data.email",
                        is(EMAIL)));
    }

    @Test
    void shouldFailGetCurrentUserProfileWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());
    }
}
