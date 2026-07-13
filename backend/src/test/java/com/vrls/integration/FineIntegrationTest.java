package com.vrls.integration;

import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.entity.Fine;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FineIntegrationTest extends BaseIntegrationTest {

    private String userToken;
    private String officerToken;

    @BeforeEach
    void setUp() throws Exception {

        userToken = loginAsUser();
        officerToken = loginAsOfficer();
    }

    @Test
    void shouldIssueFineSuccessfully() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        owner.getId());

        postJsonWithToken(
                "/fines/issue",
                request,
                officerToken)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Fine issued successfully")))
                .andExpect(jsonPath("$.data.vehicleId",
                        is(vehicle.getId().intValue())))
                .andExpect(jsonPath("$.data.userId",
                        is(owner.getId().intValue())))
                .andExpect(jsonPath("$.data.violationType",
                        is("Speeding")))
                .andExpect(jsonPath("$.data.paymentStatus",
                        is("UNPAID")));

        assertEquals(1L, fineRepository.count());

        Fine fine = fineRepository.findAll().get(0);

        assertEquals(owner.getId(), fine.getUser().getId());
        assertEquals(vehicle.getId(), fine.getVehicle().getId());
        assertEquals(officer.getId(), fine.getIssuedBy().getId());
        assertEquals("UNPAID", fine.getPaymentStatus());
        assertEquals("ISSUED", fine.getStatus());
        assertNotNull(fine.getFineNumber());
        assertEquals(new BigDecimal("500"), fine.getFineAmount());
        assertEquals(new BigDecimal("500"), fine.getTotalAmount());
    }

    @Test
    void shouldReturn404WhenVehicleNotFound() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        999999L,
                        owner.getId());

        postJsonWithToken(
                "/fines/issue",
                request,
                officerToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenUserNotFound() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        999999L);

        postJsonWithToken(
                "/fines/issue",
                request,
                officerToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenUserIssuesFine() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        owner.getId());

        postJsonWithToken(
                "/fines/issue",
                request,
                userToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailIssueFineWithoutAuthentication() throws Exception {

        User owner = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        owner.getId());

        postJson("/fines/issue", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailWhenViolationTypeIsBlank() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        owner.getId());

        request.setViolationType("");

        postJsonWithToken(
                "/fines/issue",
                request,
                officerToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFailWhenAmountIsNegative() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        owner.getId());

        request.setAmount(new BigDecimal("-100"));

        postJsonWithToken(
                "/fines/issue",
                request,
                officerToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFailWhenDueDateIsNull() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        IssueFineRequestDTO request =
                createIssueFineRequest(
                        vehicle.getId(),
                        owner.getId());

        request.setDueDate(null);

        postJsonWithToken(
                "/fines/issue",
                request,
                officerToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetFineSuccessfully() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);

        getJsonWithToken(
                "/fines/" + fine.getId(),
                userToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Fine retrieved successfully")))
                .andExpect(jsonPath("$.data.id",
                        is(fine.getId().intValue())))
                .andExpect(jsonPath("$.data.paymentStatus",
                        is("UNPAID")))
                .andExpect(jsonPath("$.data.violationType",
                        is("Speeding")));
    }

    @Test
    void shouldReturn404WhenFineNotFound() throws Exception {

        getJsonWithToken(
                "/fines/999999",
                userToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailGetFineWithoutAuthentication() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);

        mockMvc.perform(get("/fines/" + fine.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUserFines() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        createFine(vehicle, owner, officer);

        getJsonWithToken(
                "/fines/user/" + owner.getId(),
                officerToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("User fines retrieved successfully")))
                .andExpect(jsonPath("$.data.length()", is(1)));
    }

    @Test
    void shouldReturnEmptyUserFines() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        getJsonWithToken(
                "/fines/user/" + owner.getId(),
                officerToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", is(0)));
    }

    @Test
    void shouldReturn403WhenUserRequestsUserFines() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        getJsonWithToken(
                "/fines/user/" + owner.getId(),
                userToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnUserUnpaidFines() throws Exception {

        String adminToken = loginAsAdmin();

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        createFine(vehicle, owner, officer);

        getJsonWithToken(
                "/fines/user/" + owner.getId() + "/unpaid",
                adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("User unpaid fines retrieved successfully")))
                .andExpect(jsonPath("$.data.length()", is(1)));
    }

    @Test
    void shouldReturnEmptyUserUnpaidFines() throws Exception {

        String adminToken = loginAsAdmin();

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        getJsonWithToken(
                "/fines/user/" + owner.getId() + "/unpaid",
                adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", is(0)));
    }

    @Test
    void shouldReturn403WhenOfficerRequestsUserUnpaidFines() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        getJsonWithToken(
                "/fines/user/" + owner.getId() + "/unpaid",
                officerToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnMyFines() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        createFine(vehicle, owner, officer);

        getJsonWithToken("/fines/my", userToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("My fines retrieved successfully")))
                .andExpect(jsonPath("$.data.length()", is(1)));
    }

    @Test
    void shouldFailGetMyFinesWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/fines/my"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnMyUnpaidFines() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);
        fine.setPaymentStatus("PAID");
        fineRepository.save(fine);

        createFine(vehicle, owner, officer);

        getJsonWithToken("/fines/my/unpaid", userToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("My unpaid fines retrieved successfully")))
                .andExpect(jsonPath("$.data.length()", is(1)));
    }

    @Test
    void shouldFailGetMyUnpaidFinesWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/fines/my/unpaid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldPayFineSuccessfully() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);

        mockMvc.perform(
                        post("/fines/" + fine.getId() + "/pay")
                                .header("Authorization", "Bearer " + userToken)
                                .param("paymentMethod", "VISA")
                                .param("transactionId", "TXN123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Fine paid successfully")))
                .andExpect(jsonPath("$.data.paymentStatus",
                        is("PAID")));

        Fine updated = fineRepository.findById(fine.getId())
                .orElseThrow();

        assertEquals("PAID", updated.getPaymentStatus());
        assertEquals("VISA", updated.getPaymentMethod());
        assertEquals("TXN123456", updated.getTransactionId());
        assertNotNull(updated.getPaymentDate());
    }

    @Test
    void shouldReturn404WhenPayingUnknownFine() throws Exception {

        mockMvc.perform(
                        post("/fines/999999/pay")
                                .header("Authorization", "Bearer " + userToken)
                                .param("paymentMethod", "VISA")
                                .param("transactionId", "TXN123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenFineAlreadyPaid() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);

        fine.setPaymentStatus("PAID");
        fineRepository.save(fine);

        mockMvc.perform(
                        post("/fines/" + fine.getId() + "/pay")
                                .header("Authorization", "Bearer " + userToken)
                                .param("paymentMethod", "VISA")
                                .param("transactionId", "TXN123"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn403WhenOfficerPaysFine() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);

        mockMvc.perform(
                        post("/fines/" + fine.getId() + "/pay")
                                .header("Authorization", "Bearer " + officerToken)
                                .param("paymentMethod", "VISA")
                                .param("transactionId", "TXN123"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailPayFineWithoutAuthentication() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User officer = userRepository.findByUsername(OFFICER_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Fine fine = createFine(vehicle, owner, officer);

        mockMvc.perform(
                        post("/fines/" + fine.getId() + "/pay")
                                .param("paymentMethod", "VISA")
                                .param("transactionId", "TXN123"))
                .andExpect(status().isUnauthorized());
    }

}