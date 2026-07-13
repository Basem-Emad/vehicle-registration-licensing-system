package com.vrls.service.impl;

import com.vrls.config.JwtTokenProvider;
import com.vrls.dto.response.AuthResponse;
import com.vrls.exception.DuplicateResourceException;
import com.vrls.exception.InvalidCredentialsException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.RoleRepository;
import com.vrls.repository.UserRepository;
import com.vrls.dto.request.LoginRequest;
import com.vrls.dto.request.RegisterRequest;
import com.vrls.entity.Role;
import com.vrls.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;


@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;


    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest(
                "basem",
                "123456"
        );

        Role role = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("basem")
                .email("basem@gmail.com")
                .passwordHash("encodedPassword")
                .firstName("Basem")
                .lastName("Emad")
                .roles(Set.of(role))
                .build();

        when(userRepository.findByUsername("basem"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "123456",
                "encodedPassword"))
                .thenReturn(true);

        when(jwtTokenProvider.generateTokenFromUsername(
                eq("basem"),
                anySet()))
                .thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals(user.getId(), response.getUserId());
        assertEquals("basem", response.getUsername());
        assertEquals("jwt-token", response.getAccessToken());
        assertTrue(response.getRoles().contains("ROLE_USER"));

        verify(userRepository).findByUsername("basem");
        verify(passwordEncoder).matches("123456", "encodedPassword");
        verify(jwtTokenProvider).generateTokenFromUsername(eq("basem"), anySet());
    }

    @Test
    void shouldThrowInvalidCredentialsWhenUsernameNotFound() {

        LoginRequest request = new LoginRequest(
                "basem",
                "123456"
        );

        when(userRepository.findByUsername("basem"))
                .thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid username or password", exception.getMessage());

        verify(userRepository).findByUsername("basem");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtTokenProvider, never()).generateTokenFromUsername(anyString(), anySet());
    }

    @Test
    void shouldThrowInvalidCredentialsWhenPasswordIncorrect() {

        LoginRequest request = new LoginRequest(
                "basem",
                "wrongPassword"
        );

        Role role = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("basem")
                .email("basem@gmail.com")
                .passwordHash("encodedPassword")
                .firstName("Basem")
                .lastName("Emad")
                .roles(Set.of(role))
                .build();

        when(userRepository.findByUsername("basem"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword",
                "encodedPassword"))
                .thenReturn(false);

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.login(request)
        );

        assertEquals("Invalid username or password", exception.getMessage());

        verify(userRepository).findByUsername("basem");
        verify(passwordEncoder).matches("wrongPassword", "encodedPassword");
        verify(jwtTokenProvider, never()).generateTokenFromUsername(anyString(), anySet());
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "basem",
                "basem@gmail.com",
                "123456",
                "Basem",
                "Emad",
                "12345678901234",
                "01012345678"
        );

        Role defaultRole = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        when(userRepository.existsByUsername(request.getUsername()))
                .thenReturn(false);

        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.of(defaultRole));

        when(passwordEncoder.encode(request.getPassword()))
                .thenReturn("encodedPassword");

        authService.registerUser(request);

        verify(userRepository).existsByUsername(request.getUsername());
        verify(userRepository).existsByEmail(request.getEmail());
        verify(roleRepository).findByRoleName("ROLE_USER");
        verify(passwordEncoder).encode(request.getPassword());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(request.getUsername(), savedUser.getUsername());
        assertEquals(request.getEmail(), savedUser.getEmail());
        assertEquals(request.getFirstName(), savedUser.getFirstName());
        assertEquals(request.getLastName(), savedUser.getLastName());
        assertEquals(request.getNationalId(), savedUser.getNationalId());
        assertEquals(request.getPhoneNumber(), savedUser.getPhoneNumber());
        assertEquals("encodedPassword", savedUser.getPasswordHash());
        assertTrue(savedUser.getRoles().contains(defaultRole));
        assertTrue(savedUser.isActive());
        assertFalse(savedUser.isEmailVerified());
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenUsernameExists() {

        RegisterRequest request = new RegisterRequest(
                "basem",
                "basem@gmail.com",
                "123456",
                "Basem",
                "Emad",
                "12345678901234",
                "01012345678"
        );

        when(userRepository.existsByUsername(request.getUsername()))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> authService.registerUser(request)
        );

        assertEquals("Username is already taken", exception.getMessage());

        verify(userRepository).existsByUsername(request.getUsername());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(roleRepository, never()).findByRoleName(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenEmailExists() {

        RegisterRequest request = new RegisterRequest(
                "basem",
                "basem@gmail.com",
                "123456",
                "Basem",
                "Emad",
                "12345678901234",
                "01012345678"
        );

        when(userRepository.existsByUsername(request.getUsername()))
                .thenReturn(false);

        when(userRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> authService.registerUser(request)
        );

        assertEquals("Email is already registered", exception.getMessage());

        verify(userRepository).existsByUsername(request.getUsername());
        verify(userRepository).existsByEmail(request.getEmail());
        verify(roleRepository, never()).findByRoleName(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
}