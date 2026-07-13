package com.vrls.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vrls.dto.request.*;
import com.vrls.entity.*;
import com.vrls.repository.*;
import com.vrls.dto.request.IssueFineRequestDTO;
import com.vrls.entity.Fine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected RoleRepository roleRepository;

    @Autowired
    protected VehicleRepository vehicleRepository;

    @Autowired
    protected LicenseRepository licenseRepository;

    @Autowired
    protected InspectionRepository inspectionRepository;

    @Autowired
    protected FineRepository fineRepository;

    @Autowired
    protected NotificationRepository notificationRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    protected static final String ADMIN_USERNAME = "admin";
    protected static final String ADMIN_PASSWORD = "123456";
    protected static final String ADMIN_EMAIL = "admin@gmail.com";

    protected static final String USERNAME = "basem";
    protected static final String PASSWORD = "123456";
    protected static final String EMAIL = "basem@gmail.com";

    protected static final String INSPECTOR_USERNAME = "inspector";
    protected static final String INSPECTOR_PASSWORD = "123456";
    protected static final String INSPECTOR_EMAIL = "inspector@gmail.com";

    protected static final String OFFICER_USERNAME = "officer";
    protected static final String OFFICER_PASSWORD = "123456";
    protected static final String OFFICER_EMAIL = "officer@gmail.com";

    protected String asJson(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }

    protected ResultActions postJson(String url, Object body) throws Exception {
        return mockMvc.perform(
                post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(body))
        );
    }

    protected ResultActions putJson(String url, Object body) throws Exception {
        return mockMvc.perform(
                put(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(body))
        );
    }

    protected ResultActions postJsonWithToken(
            String url,
            Object body,
            String token
    ) throws Exception {

        return mockMvc.perform(
                post(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(body))
        );
    }

    protected ResultActions getJsonWithToken(
            String url,
            String token
    ) throws Exception {

        return mockMvc.perform(
                get(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
        );
    }

    protected ResultActions putJsonWithToken(
            String url,
            Object body,
            String token
    ) throws Exception {

        return mockMvc.perform(
                put(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(asJson(body))
        );
    }

    protected ResultActions putJsonWithToken(
            String url,
            String token
    ) throws Exception {

        return mockMvc.perform(
                put(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
        );
    }

    protected User createDefaultUser() {

        Role role = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow();

        User user = User.builder()
                .username(USERNAME)
                .email(EMAIL)
                .passwordHash(passwordEncoder.encode(PASSWORD))
                .firstName("Basem")
                .lastName("Emad")
                .nationalId("30201011234567")
                .phoneNumber("01012345678")
                .isActive(true)
                .isEmailVerified(false)
                .roles(Set.of(role))
                .build();

        return userRepository.save(user);
    }

    protected String loginAsUser() throws Exception {

        userRepository.findByUsername(USERNAME)
                .orElseGet(this::createDefaultUser);

        LoginRequest request =
                new LoginRequest(USERNAME, PASSWORD);

        String response = postJson("/auth/login", request)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(response);

        return json.get("data")
                .get("accessToken")
                .asText();
    }

    protected User createAdminUser() {

        Role role = roleRepository.findByRoleName("ROLE_ADMIN")
                .orElseThrow();

        User user = User.builder()
                .username(ADMIN_USERNAME)
                .email(ADMIN_EMAIL)
                .passwordHash(passwordEncoder.encode(ADMIN_PASSWORD))
                .firstName("System")
                .lastName("Admin")
                .nationalId("30201011234568")
                .phoneNumber("01099999999")
                .isActive(true)
                .isEmailVerified(true)
                .roles(Set.of(role))
                .build();

        return userRepository.save(user);
    }

    protected String loginAsAdmin() throws Exception {

        userRepository.findByUsername(ADMIN_USERNAME)
                .orElseGet(this::createAdminUser);

        LoginRequest request =
                new LoginRequest(
                        ADMIN_USERNAME,
                        ADMIN_PASSWORD);

        String response = postJson("/auth/login", request)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data")
                .path("accessToken")
                .asText();
    }

    protected User createInspectorUser() {

        Role role = roleRepository.findByRoleName("ROLE_INSPECTOR")
                .orElseThrow();

        User inspector = User.builder()
                .username(INSPECTOR_USERNAME)
                .email(INSPECTOR_EMAIL)
                .passwordHash(passwordEncoder.encode(INSPECTOR_PASSWORD))
                .firstName("Test")
                .lastName("Inspector")
                .nationalId("30201011234569")
                .phoneNumber("01077777777")
                .isActive(true)
                .isEmailVerified(true)
                .roles(Set.of(role))
                .build();

        return userRepository.save(inspector);
    }

    protected String loginAsInspector() throws Exception {

        userRepository.findByUsername(INSPECTOR_USERNAME)
                .orElseGet(this::createInspectorUser);

        LoginRequest request =
                new LoginRequest(
                        INSPECTOR_USERNAME,
                        INSPECTOR_PASSWORD);

        String response = postJson("/auth/login", request)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data")
                .path("accessToken")
                .asText();
    }

    protected User getOrCreateLicenseIssuer() {

        return userRepository.findByUsername(ADMIN_USERNAME)
                .orElseGet(this::createAdminUser);
    }

    protected License createLicense(User user) {

        License license = License.builder()
                .user(user)
                .issuedBy(getOrCreateLicenseIssuer())
                .licenseNumber("LIC-123456")
                .licenseClass("B")
                .licenseType("PRIVATE")
                .issueDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusYears(5))
                .status("ACTIVE")
                .feeAmount(new BigDecimal("300.00"))
                .feePaid(false)
                .build();

        return licenseRepository.save(license);
    }

    protected License createExpiredLicense(User user) {

        License license = License.builder()
                .user(user)
                .issuedBy(getOrCreateLicenseIssuer())
                .licenseNumber("LIC-EXPIRED")
                .licenseClass("B")
                .licenseType("PRIVATE")
                .issueDate(LocalDate.now().minusYears(6))
                .expiryDate(LocalDate.now().minusDays(1))
                .status("EXPIRED")
                .feeAmount(new BigDecimal("300.00"))
                .feePaid(true)
                .build();

        return licenseRepository.save(license);
    }

    protected IssueLicenseRequestDTO createIssueLicenseRequest(Long userId) {

        IssueLicenseRequestDTO dto = new IssueLicenseRequestDTO();

        dto.setUserId(userId);
        dto.setLicenseClass("B");
        dto.setLicenseType("PRIVATE");

        return dto;
    }

    protected RenewLicenseRequestDTO createRenewLicenseRequest() {

        RenewLicenseRequestDTO dto = new RenewLicenseRequestDTO();

        dto.setLicenseClass("C");
        dto.setNotes("Renew test");

        return dto;
    }


    protected ScheduleInspectionRequestDTO createScheduleInspectionRequest(Long vehicleId) {

        ScheduleInspectionRequestDTO dto =
                new ScheduleInspectionRequestDTO();

        dto.setVehicleId(vehicleId);
        dto.setInspectionType("Periodic");
        dto.setAppointmentDate(LocalDate.now().plusDays(3));
        dto.setAppointmentTime(LocalTime.of(10, 30));

        return dto;
    }

    protected CompleteInspectionRequestDTO createCompleteInspectionRequest() {

        CompleteInspectionRequestDTO dto =
                new CompleteInspectionRequestDTO();

        dto.setIsPassed(true);
        dto.setBrakesCondition("Excellent");
        dto.setTiresCondition("Excellent");
        dto.setLightsCondition("Excellent");
        dto.setEmissionLevel(new BigDecimal("12.50"));
        dto.setRemarks("Everything OK");

        return dto;
    }

    protected Inspection createInspection(
            Vehicle vehicle,
            User inspector) {

        Inspection inspection =
                Inspection.builder()
                        .inspectionNumber("INS-123456")
                        .vehicle(vehicle)
                        .user(vehicle.getOwner())
                        .inspector(inspector)
                        .inspectionType("Periodic")
                        .inspectionDate(LocalDate.now())
                        .appointmentDate(LocalDate.now().plusDays(2))
                        .appointmentTime(LocalTime.of(10, 0))
                        .status("SCHEDULED")
                        .build();

        return inspectionRepository.save(inspection);
    }

    protected VehicleRequestDTO createVehicleRequest() {

        VehicleRequestDTO dto = new VehicleRequestDTO();

        dto.setVin("1HGCM82633A123456");
        dto.setMake("Toyota");
        dto.setModel("Corolla");
        dto.setYear(2024);
        dto.setColor("White");
        dto.setFuelType("Gasoline");
        dto.setTransmission("Automatic");
        dto.setEngineCapacity("1600");
        dto.setChassisNumber("CH123456789");
        dto.setVehicleType("Sedan");

        return dto;
    }

    protected Vehicle createVehicle(User owner) {

        return createVehicle(owner, "PENDING_APPROVAL");
    }

    protected Vehicle createVehicle(User owner, String status) {

        Vehicle vehicle = Vehicle.builder()
                .vin("1HGCM82633A123456")
                .make("Toyota")
                .model("Corolla")
                .year(2024)
                .color("White")
                .fuelType("Gasoline")
                .transmission("Automatic")
                .engineCapacity("1600")
                .chassisNumber("CH123456789")
                .vehicleType("Sedan")
                .status(status)
                .owner(owner)
                .build();

        return vehicleRepository.save(vehicle);
    }

    protected User createOfficerUser() {

        Role role = roleRepository.findByRoleName("ROLE_OFFICER")
                .orElseThrow();

        User officer = User.builder()
                .username(OFFICER_USERNAME)
                .email(OFFICER_EMAIL)
                .passwordHash(passwordEncoder.encode(OFFICER_PASSWORD))
                .firstName("Traffic")
                .lastName("Officer")
                .nationalId("30201011234570")
                .phoneNumber("01088888888")
                .isActive(true)
                .isEmailVerified(true)
                .roles(Set.of(role))
                .build();

        return userRepository.save(officer);
    }

    protected String loginAsOfficer() throws Exception {

        userRepository.findByUsername(OFFICER_USERNAME)
                .orElseGet(this::createOfficerUser);

        LoginRequest request =
                new LoginRequest(
                        OFFICER_USERNAME,
                        OFFICER_PASSWORD);

        String response = postJson("/auth/login", request)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response)
                .path("data")
                .path("accessToken")
                .asText();
    }

    protected IssueFineRequestDTO createIssueFineRequest(
            Long vehicleId,
            Long userId) {

        IssueFineRequestDTO dto = new IssueFineRequestDTO();

        dto.setVehicleId(vehicleId);
        dto.setUserId(userId);
        dto.setViolationType("Speeding");
        dto.setViolationDescription("Exceeded speed limit");
        dto.setAmount(new BigDecimal("500"));
        dto.setDueDate(LocalDate.now().plusDays(30));

        return dto;
    }

    protected Fine createFine(
            Vehicle vehicle,
            User user,
            User officer) {

        Fine fine = Fine.builder()
                .vehicle(vehicle)
                .user(user)
                .issuedBy(officer)
                .fineNumber("FINE-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .violationType("Speeding")
                .violationDescription("Exceeded speed limit")
                .violationDate(LocalDate.now())
                .fineAmount(new BigDecimal("500"))
                .totalAmount(new BigDecimal("500"))
                .paymentStatus("UNPAID")
                .status("ISSUED")
                .dueDate(LocalDate.now().plusDays(30))
                .build();

        return fineRepository.save(fine);
    }

    protected Notification createNotification(
            User user,
            String title,
            String message,
            String type,
            boolean isRead) {

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .isRead(isRead)
                .build();

        return notificationRepository.save(notification);
    }


}