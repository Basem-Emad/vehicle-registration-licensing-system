package com.vrls.integration;

import com.vrls.dto.request.CompleteInspectionRequestDTO;
import com.vrls.dto.request.ScheduleInspectionRequestDTO;
import com.vrls.entity.Inspection;
import com.vrls.entity.User;
import com.vrls.entity.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InspectionIntegrationTest extends BaseIntegrationTest {

    private String userToken;
    private String inspectorToken;

    @BeforeEach
    void setUp() throws Exception {

        userToken = loginAsUser();
        inspectorToken = loginAsInspector();
    }

    @Test
    void shouldScheduleInspectionSuccessfully() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner, "ACTIVE");

        ScheduleInspectionRequestDTO request =
                createScheduleInspectionRequest(vehicle.getId());

        postJsonWithToken(
                "/inspections/schedule",
                request,
                inspectorToken)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Inspection scheduled successfully")))
                .andExpect(jsonPath("$.data.vehicleId",
                        is(vehicle.getId().intValue())))
                .andExpect(jsonPath("$.data.status",
                        is("SCHEDULED")));

        Inspection inspection = inspectionRepository.findAll()
                .stream()
                .filter(i -> i.getVehicle().getId().equals(vehicle.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals("SCHEDULED", inspection.getStatus());
        assertEquals(vehicle.getId(), inspection.getVehicle().getId());
    }

    @Test
    void shouldReturn404WhenVehicleNotFound() throws Exception {

        ScheduleInspectionRequestDTO request =
                createScheduleInspectionRequest(99999L);

        postJsonWithToken(
                "/inspections/schedule",
                request,
                inspectorToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenUserSchedulesInspection() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        ScheduleInspectionRequestDTO request =
                createScheduleInspectionRequest(vehicle.getId());

        postJsonWithToken(
                "/inspections/schedule",
                request,
                userToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailScheduleWithoutAuthentication() throws Exception {

        User owner = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        ScheduleInspectionRequestDTO request =
                createScheduleInspectionRequest(vehicle.getId());

        postJson("/inspections/schedule", request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailWhenInspectionTypeIsBlank() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        ScheduleInspectionRequestDTO request =
                createScheduleInspectionRequest(vehicle.getId());

        request.setInspectionType("");

        postJsonWithToken(
                "/inspections/schedule",
                request,
                inspectorToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetInspectionByIdSuccessfully() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        getJsonWithToken(
                "/inspections/" + inspection.getId(),
                userToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Inspection retrieved successfully")))
                .andExpect(jsonPath("$.data.id",
                        is(inspection.getId().intValue())))
                .andExpect(jsonPath("$.data.status",
                        is("SCHEDULED")));
    }

    @Test
    void shouldReturn404WhenInspectionNotFound() throws Exception {

        getJsonWithToken(
                "/inspections/999999",
                userToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldFailGetInspectionWithoutAuthentication() throws Exception {

        User owner = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository
                .findByUsername(INSPECTOR_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        mockMvc.perform(get("/inspections/" + inspection.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnVehicleInspectionHistory() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        createInspection(vehicle, inspector);

        getJsonWithToken(
                "/inspections/vehicle/" + vehicle.getId(),
                userToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.length()", is(1)));
    }

    @Test
    void shouldReturnEmptyVehicleInspectionHistory() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        getJsonWithToken(
                "/inspections/vehicle/" + vehicle.getId(),
                userToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()", is(0)));
    }

    @Test
    void shouldCompleteInspectionSuccessfully() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        putJsonWithToken(
                "/inspections/" + inspection.getId() + "/complete",
                request,
                inspectorToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message",
                        is("Inspection completed successfully")))
                .andExpect(jsonPath("$.data.status",
                        is("PASSED")));

        Inspection updated =
                inspectionRepository.findById(inspection.getId())
                        .orElseThrow();

        assertEquals("PASSED", updated.getStatus());
        assertNotNull(updated.getNextInspectionDate());
    }

    @Test
    void shouldMarkInspectionFailed() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        request.setIsPassed(false);

        putJsonWithToken(
                "/inspections/" + inspection.getId() + "/complete",
                request,
                inspectorToken)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status",
                        is("FAILED")));

        Inspection updated =
                inspectionRepository.findById(inspection.getId())
                        .orElseThrow();

        assertEquals("FAILED", updated.getStatus());
        assertNull(updated.getNextInspectionDate());
    }

    @Test
    void shouldReturn404WhenCompletingUnknownInspection() throws Exception {

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        putJsonWithToken(
                "/inspections/999999/complete",
                request,
                inspectorToken)
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn403WhenUserCompletesInspection() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        putJsonWithToken(
                "/inspections/" + inspection.getId() + "/complete",
                request,
                userToken)
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldFailCompleteInspectionWithoutAuthentication() throws Exception {

        User owner = userRepository
                .findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository
                .findByUsername(INSPECTOR_USERNAME)
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        putJson(
                "/inspections/" + inspection.getId() + "/complete",
                request)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldFailWhenBrakesConditionBlank() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        request.setBrakesCondition("");

        putJsonWithToken(
                "/inspections/" + inspection.getId() + "/complete",
                request,
                inspectorToken)
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldSetNextInspectionDateWhenPassed() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        putJsonWithToken(
                "/inspections/" + inspection.getId() + "/complete",
                request,
                inspectorToken)
                .andExpect(status().isOk());

        Inspection updated =
                inspectionRepository.findById(inspection.getId())
                        .orElseThrow();

        assertEquals(
                LocalDate.now().plusYears(1),
                updated.getNextInspectionDate());
    }

    @Test
    void shouldNotSetNextInspectionDateWhenFailed() throws Exception {

        User owner = userRepository.findByUsername(USERNAME)
                .orElseThrow();

        User inspector = userRepository.findByUsername("inspector")
                .orElseThrow();

        Vehicle vehicle = createVehicle(owner);

        Inspection inspection =
                createInspection(vehicle, inspector);

        CompleteInspectionRequestDTO request =
                createCompleteInspectionRequest();

        request.setIsPassed(false);

        putJsonWithToken(
                "/inspections/" + inspection.getId() + "/complete",
                request,
                inspectorToken)
                .andExpect(status().isOk());

        Inspection updated =
                inspectionRepository.findById(inspection.getId())
                        .orElseThrow();

        assertNull(updated.getNextInspectionDate());
    }



}
