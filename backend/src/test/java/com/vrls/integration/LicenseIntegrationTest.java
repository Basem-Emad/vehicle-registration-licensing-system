package com.vrls.integration;

import com.vrls.dto.request.IssueLicenseRequestDTO;
import com.vrls.dto.request.RenewLicenseRequestDTO;
import com.vrls.entity.License;
import com.vrls.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LicenseIntegrationTest extends BaseIntegrationTest {

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = loginAsUser();
    }


    @Test
    void shouldIssueLicenseSuccessfully() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        IssueLicenseRequestDTO request =
                createIssueLicenseRequest(user.getId());

        postJsonWithToken("/licenses/issue", request, adminToken)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("License issued successfully")))
                .andExpect(jsonPath("$.data.userId",
                        is(user.getId().intValue())))
                .andExpect(jsonPath("$.data.licenseClass",
                        is("B")))
                .andExpect(jsonPath("$.data.status",
                        is("ACTIVE")));

        License license =
                licenseRepository.findByUserId(user.getId()).orElseThrow();

        assertEquals("ACTIVE", license.getStatus());
        assertFalse(license.getFeePaid());
    }

    @Test
    void shouldFailWhenUserAlreadyHasLicense() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        createLicense(user);

        IssueLicenseRequestDTO request =
                createIssueLicenseRequest(user.getId());

        postJsonWithToken("/licenses/issue", request, adminToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenUserNotFound() throws Exception {

        String adminToken = loginAsAdmin();

        IssueLicenseRequestDTO request =
                createIssueLicenseRequest(99999L);

        postJsonWithToken("/licenses/issue", request, adminToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenUserIsNotAdmin() throws Exception {

        IssueLicenseRequestDTO request =
                createIssueLicenseRequest(1L);

        postJsonWithToken("/licenses/issue", request, token)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailIssueLicenseWithoutToken() throws Exception {

        IssueLicenseRequestDTO request =
                createIssueLicenseRequest(1L);

        postJson("/licenses/issue", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailWhenLicenseClassIsBlank() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        IssueLicenseRequestDTO request =
                createIssueLicenseRequest(user.getId());

        request.setLicenseClass("");

        postJsonWithToken("/licenses/issue", request, adminToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRenewLicenseSuccessfully() throws Exception {

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        License license = createLicense(user);

        RenewLicenseRequestDTO request = createRenewLicenseRequest();

        postJsonWithToken(
                "/licenses/renew/" + user.getId(),
                request,
                token)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("License renewal initiated successfully")))
                .andExpect(jsonPath("$.data.licenseClass",
                        is("C")));

        License updated = licenseRepository.findById(license.getId())
                .orElseThrow();

        assertEquals("C", updated.getLicenseClass());
    }

    @Test
    void shouldReturn404WhenLicenseDoesNotExist() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        RenewLicenseRequestDTO request = createRenewLicenseRequest();

        postJsonWithToken(
                "/licenses/renew/" + user.getId(),
                request,
                token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenRenewingUnknownUser() throws Exception {

        RenewLicenseRequestDTO request = createRenewLicenseRequest();

        postJsonWithToken(
                "/licenses/renew/99999",
                request,
                token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailRenewWithoutAuthentication() throws Exception {

        RenewLicenseRequestDTO request = createRenewLicenseRequest();

        postJson("/licenses/renew/1", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailWhenLicenseClassIsBlankOnRenew() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        createLicense(user);

        RenewLicenseRequestDTO request = createRenewLicenseRequest();
        request.setLicenseClass("");

        postJsonWithToken(
                "/licenses/renew/" + user.getId(),
                request,
                token)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetLicenseByIdSuccessfully() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        License license = createLicense(user);

        getJsonWithToken("/licenses/" + license.getId(), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("License retrieved successfully")))
                .andExpect(jsonPath("$.data.id",
                        is(license.getId().intValue())))
                .andExpect(jsonPath("$.data.userId",
                        is(user.getId().intValue())))
                .andExpect(jsonPath("$.data.licenseClass",
                        is("B")));
    }

    @Test
    void shouldReturn404WhenLicenseNotFound() throws Exception {

        getJsonWithToken("/licenses/999999", token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailGetLicenseWithoutAuthentication() throws Exception {

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        License license = createLicense(user);

        mockMvc.perform(get("/licenses/" + license.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnExpiredLicenses() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        createExpiredLicense(user);

        getJsonWithToken("/licenses/expired", adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.length()", is(1)));
    }

    @Test
    void shouldReturnEmptyExpiredLicenseList() throws Exception {

        String adminToken = loginAsAdmin();

        getJsonWithToken("/licenses/expired", adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", is(0)));
    }

    @Test
    void shouldReturn403WhenUserRequestsExpiredLicenses() throws Exception {

        getJsonWithToken("/licenses/expired", token)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailExpiredLicensesWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/licenses/expired"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldPayLicenseFeeSuccessfully() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        License license = createLicense(user);

        postJsonWithToken(
                "/licenses/" + license.getId()
                        + "/pay?paymentMethod=VISA&transactionId=TX12345",
                null,
                token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("License fee paid successfully")))
                .andExpect(jsonPath("$.data.feePaid",
                        is(true)));

        License updated = licenseRepository.findById(license.getId())
                .orElseThrow();

        assertTrue(updated.getFeePaid());
    }

    @Test
    void shouldFailWhenLicenseFeeAlreadyPaid() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        License license = createLicense(user);

        postJsonWithToken(
                "/licenses/" + license.getId()
                        + "/pay?paymentMethod=VISA&transactionId=TX123",
                null,
                token)
                .andExpect(status().isOk());

        postJsonWithToken(
                "/licenses/" + license.getId()
                        + "/pay?paymentMethod=VISA&transactionId=TX999",
                null,
                token)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenPayingUnknownLicense() throws Exception {

        postJsonWithToken(
                "/licenses/999999/pay?paymentMethod=VISA&transactionId=TX123",
                null,
                token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailPayWithoutAuthentication() throws Exception {

        mockMvc.perform(post("/licenses/1/pay")
                        .param("paymentMethod", "VISA")
                        .param("transactionId", "TX123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn403WhenAdminPaysLicense() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        License license = createLicense(user);

        postJsonWithToken(
                "/licenses/" + license.getId()
                        + "/pay?paymentMethod=VISA&transactionId=TX123",
                null,
                adminToken)
                .andExpect(status().isForbidden());
    }
}