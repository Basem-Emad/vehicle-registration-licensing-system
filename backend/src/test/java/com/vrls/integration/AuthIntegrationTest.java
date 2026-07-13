package com.vrls.integration;

import com.vrls.dto.request.LoginRequest;
import com.vrls.dto.request.RegisterRequest;
import com.vrls.entity.User;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        RegisterRequest request = createDefaultRegisterRequest();

        postJson("/auth/register", request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User registered successfully")))
                .andExpect(jsonPath("$.data").doesNotExist());

        User savedUser = userRepository.findByUsername(USERNAME).orElseThrow();

        assertEquals(EMAIL, savedUser.getEmail());
        assertEquals("Basem", savedUser.getFirstName());
        assertEquals("Emad", savedUser.getLastName());
        assertEquals("30201011234567", savedUser.getNationalId());
        assertEquals("01012345678", savedUser.getPhoneNumber());
        assertFalse(savedUser.isEmailVerified());
        assertTrue(savedUser.isActive());
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {

        createDefaultUser();

        LoginRequest request = new LoginRequest(
                USERNAME,
                PASSWORD
        );

        postJson("/auth/login", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Login successful")))
                .andExpect(jsonPath("$.data.username", is(USERNAME)))
                .andExpect(jsonPath("$.data.email", is(EMAIL)))
                .andExpect(jsonPath("$.data.accessToken").isString());
    }

    @Test
    void shouldFailWhenUsernameAlreadyExists() throws Exception {

        postJson("/auth/register", createDefaultRegisterRequest())
                .andExpect(status().isCreated());

        RegisterRequest duplicate = new RegisterRequest(
                USERNAME,
                "another@gmail.com",
                PASSWORD,
                "Ali",
                "Ahmed",
                "30201011234568",
                "01099999999"
        );

        postJson("/auth/register", duplicate)
                .andExpect(status().isConflict());
    }

    @Test
    void shouldFailWhenEmailAlreadyExists() throws Exception {

        postJson("/auth/register", createDefaultRegisterRequest())
                .andExpect(status().isCreated());

        RegisterRequest duplicate = new RegisterRequest(
                "ahmed",
                EMAIL,
                PASSWORD,
                "Ahmed",
                "Ali",
                "30201011234569",
                "01111111111"
        );

        postJson("/auth/register", duplicate)
                .andExpect(status().isConflict());
    }

    @Test
    void shouldFailLoginWithWrongPassword() throws Exception {

        createDefaultUser();

        LoginRequest request = new LoginRequest(
                USERNAME,
                "wrongpassword"
        );

        postJson("/auth/login", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailLoginWhenUserDoesNotExist() throws Exception {

        LoginRequest request = new LoginRequest(
                "unknown",
                PASSWORD
        );

        postJson("/auth/login", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailWhenEmailIsInvalid() throws Exception {

        RegisterRequest request = new RegisterRequest(
                USERNAME,
                "invalid-email",
                PASSWORD,
                "Basem",
                "Emad",
                "30201011234567",
                "01012345678"
        );

        postJson("/auth/register", request)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFailWhenUsernameIsEmpty() throws Exception {

        RegisterRequest request = new RegisterRequest(
                "",
                EMAIL,
                PASSWORD,
                "Basem",
                "Emad",
                "30201011234567",
                "01012345678"
        );

        postJson("/auth/register", request)
                .andExpect(status().isBadRequest());
    }

    private RegisterRequest createDefaultRegisterRequest() {
        return new RegisterRequest(
                USERNAME,
                EMAIL,
                PASSWORD,
                "Basem",
                "Emad",
                "30201011234567",
                "01012345678"
        );
    }
}