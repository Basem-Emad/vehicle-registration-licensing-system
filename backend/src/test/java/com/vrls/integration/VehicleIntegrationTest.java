package com.vrls.integration;

import com.vrls.dto.request.VehicleRequestDTO;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import com.vrls.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
                        is("VIN123456789")))
                .andExpect(jsonPath("$.data.status",
                        is("PENDING_APPROVAL")));

        Vehicle vehicle = vehicleRepository.findByVin("VIN123456789")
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
                        is("VIN123456789")));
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
}