package com.vrls.integration;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VehicleIntegrationTest extends BaseIntegrationTest {

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = loginAsUser();
    }

    @Test
    void shouldRegisterVehicleSuccessfully() throws Exception {

        VehicleRequestDTO request = createVehicleRequest();

        postJsonWithToken("/vehicles/register", request, token)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Vehicle registration initiated successfully")))
                .andExpect(jsonPath("$.data.vin",
                        is("1HGCM82633A123456")))
                .andExpect(jsonPath("$.data.status",
                        is("PENDING_APPROVAL")));

        Vehicle vehicle = vehicleRepository.findByVin("1HGCM82633A123456")
                .orElseThrow();

        assertEquals("Toyota", vehicle.getMake());
        assertEquals("Corolla", vehicle.getModel());
        assertEquals("PENDING_APPROVAL", vehicle.getStatus());
        assertNotNull(vehicle.getOwner());
    }

    @Test
    void shouldFailWhenVinAlreadyExists() throws Exception {

        VehicleRequestDTO request = createVehicleRequest();

        postJsonWithToken("/vehicles/register", request, token)
                .andExpect(status().isCreated());

        postJsonWithToken("/vehicles/register", request, token)
                .andExpect(status().isConflict());
    }

    @Test
    void shouldFailWhenVinIsEmpty() throws Exception {

        VehicleRequestDTO request = createVehicleRequest();
        request.setVin("");

        postJsonWithToken("/vehicles/register", request, token)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFailWhenYearIsInvalid() throws Exception {

        VehicleRequestDTO request = createVehicleRequest();
        request.setYear(1800);

        postJsonWithToken("/vehicles/register", request, token)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldFailWhenUserIsNotAuthenticated() throws Exception {

        VehicleRequestDTO request = createVehicleRequest();

        postJson("/vehicles/register", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldGetVehicleByIdSuccessfully() throws Exception {

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        getJsonWithToken("/vehicles/" + vehicle.getId(), token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Vehicle retrieved successfully")))
                .andExpect(jsonPath("$.data.id",
                        is(vehicle.getId().intValue())))
                .andExpect(jsonPath("$.data.vin",
                        is(vehicle.getVin())));
    }

    @Test
    void shouldReturn404WhenVehicleNotFound() throws Exception {

        getJsonWithToken("/vehicles/99999", token)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailGetVehicleWithoutToken() throws Exception {

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        mockMvc.perform(get("/vehicles/" + vehicle.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnCurrentUserVehicles() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        createVehicle(user);

        getJsonWithToken("/vehicles/my/vehicles", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.length()", is(1)))
                .andExpect(jsonPath("$.data[0].vin",
                        is("1HGCM82633A123456")));
    }

    @Test
    void shouldReturnEmptyVehicleList() throws Exception {

        getJsonWithToken("/vehicles/my/vehicles", token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", is(0)));
    }

    @Test
    void shouldApproveVehicleSuccessfully() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        putJsonWithToken(
                "/vehicles/" + vehicle.getId() + "/approve",
                adminToken
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Vehicle approved successfully")))
                .andExpect(jsonPath("$.data.status",
                        is("APPROVED")));

        Vehicle updated =
                vehicleRepository.findById(vehicle.getId()).orElseThrow();

        assertEquals("APPROVED", updated.getStatus());
    }

    @Test
    void shouldReturn404WhenApprovingUnknownVehicle() throws Exception {

        String adminToken = loginAsAdmin();

        putJsonWithToken(
                "/vehicles/999999/approve",
                adminToken
        )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenUserTriesToApproveVehicle() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        putJsonWithToken(
                "/vehicles/" + vehicle.getId() + "/approve",
                token
        )
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnAllVehiclesForAdmin() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        createVehicle(user);

        getJsonWithToken("/vehicles", adminToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("All vehicles retrieved successfully")))
                .andExpect(jsonPath("$.data.content.length()", is(1)));
    }

    @Test
    void shouldReturn403WhenUserRequestsAllVehicles() throws Exception {

        getJsonWithToken("/vehicles", token)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailGetAllVehiclesWithoutAuthentication() throws Exception {

        mockMvc.perform(get("/vehicles"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldUpdateVehicleSuccessfully() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        VehicleRequestDTO request = createVehicleRequest();
        request.setVin("1HGCM82633A123456");
        request.setColor("Black");

        putJsonWithToken(
                "/vehicles/" + vehicle.getId(),
                request,
                token)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Vehicle updated successfully")))
                .andExpect(jsonPath("$.data.color",
                        is("Black")));

        Vehicle updated = vehicleRepository.findById(vehicle.getId())
                .orElseThrow();

        assertEquals("Black", updated.getColor());
        assertEquals("PENDING_APPROVAL", updated.getStatus());
    }

    @Test
    void shouldReturn404WhenUpdatingVehicleOwnedByAnotherUser() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        String officerToken = loginAsOfficer();

        VehicleRequestDTO request = createVehicleRequest();

        putJsonWithToken(
                "/vehicles/" + vehicle.getId(),
                request,
                officerToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailUpdateVehicleWithoutAuthentication() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        VehicleRequestDTO request = createVehicleRequest();

        mockMvc.perform(
                        put("/vehicles/" + vehicle.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(asJson(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldDeleteVehicleSuccessfully() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        mockMvc.perform(
                        delete("/vehicles/" + vehicle.getId())
                                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Vehicle deleted successfully")));

        assertTrue(vehicleRepository.findById(vehicle.getId()).isEmpty());
    }

    @Test
    void shouldReturn404WhenDeletingVehicleOwnedByAnotherUser() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        String officerToken = loginAsOfficer();

        mockMvc.perform(
                        delete("/vehicles/" + vehicle.getId())
                                .header("Authorization", "Bearer " + officerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailDeleteVehicleWithoutAuthentication() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        mockMvc.perform(
                        delete("/vehicles/" + vehicle.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectVehicleSuccessfully() throws Exception {

        String adminToken = loginAsAdmin();

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        putJsonWithToken(
                "/vehicles/" + vehicle.getId() + "/reject",
                adminToken
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Vehicle rejected successfully")))
                .andExpect(jsonPath("$.data.status",
                        is("REJECTED")));

        Vehicle updated =
                vehicleRepository.findById(vehicle.getId()).orElseThrow();

        assertEquals("REJECTED", updated.getStatus());
    }

    @Test
    void shouldReturn404WhenRejectingUnknownVehicle() throws Exception {

        String adminToken = loginAsAdmin();

        putJsonWithToken(
                "/vehicles/999999/reject",
                adminToken
        )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenUserTriesToRejectVehicle() throws Exception {

        User user = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(user);

        putJsonWithToken(
                "/vehicles/" + vehicle.getId() + "/reject",
                token
        )
                .andExpect(status().isForbidden());
    }
}