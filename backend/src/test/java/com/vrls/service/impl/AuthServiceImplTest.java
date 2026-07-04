package com.vrls.service.impl;

import com.vrls.config.JwtTokenProvider;
import com.vrls.dto.response.AuthResponse;
import com.vrls.exception.DuplicateResourceException;
import com.vrls.exception.InvalidCredentialsException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.RoleRepository;
import com.vrls.repository.UserRepository;
import com.vrls.dto.request.LoginRequest;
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
        assertEquals("jwt-token", response.getToken());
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

        Role defaultRole = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        when(userRepository.existsByUsername("basem"))
                .thenReturn(false);

        when(userRepository.existsByEmail("basem@gmail.com"))
                .thenReturn(false);

        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.of(defaultRole));

        when(passwordEncoder.encode("123456"))
                .thenReturn("encodedPassword");

        authService.registerUser(
                "basem",
                "basem@gmail.com",
                "123456",
                "Basem",
                "Emad",
                "12345678901234",
                "01012345678"
        );

        verify(userRepository).existsByUsername("basem");
        verify(userRepository).existsByEmail("basem@gmail.com");
        verify(roleRepository).findByRoleName("ROLE_USER");
        verify(passwordEncoder).encode("123456");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("basem", savedUser.getUsername());
        assertEquals("basem@gmail.com", savedUser.getEmail());
        assertEquals("Basem", savedUser.getFirstName());
        assertEquals("Emad", savedUser.getLastName());
        assertEquals("12345678901234", savedUser.getNationalId());
        assertEquals("01012345678", savedUser.getPhoneNumber());
        assertEquals("encodedPassword", savedUser.getPasswordHash());
        assertTrue(savedUser.getRoles().contains(defaultRole));
        assertTrue(savedUser.getIsActive());
        assertFalse(savedUser.getIsEmailVerified());
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenUsernameExists() {

        when(userRepository.existsByUsername("basem"))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> authService.registerUser(
                        "basem",
                        "basem@gmail.com",
                        "123456",
                        "Basem",
                        "Emad",
                        "12345678901234",
                        "01012345678"
                )
        );

        assertEquals("Username is already taken", exception.getMessage());

        verify(userRepository).existsByUsername("basem");
        verify(userRepository, never()).existsByEmail(anyString());
        verify(roleRepository, never()).findByRoleName(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowDuplicateResourceExceptionWhenEmailExists() {

        when(userRepository.existsByUsername("basem"))
                .thenReturn(false);

        when(userRepository.existsByEmail("basem@gmail.com"))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> authService.registerUser(
                        "basem",
                        "basem@gmail.com",
                        "123456",
                        "Basem",
                        "Emad",
                        "12345678901234",
                        "01012345678"
                )
        );

        assertEquals("Email is already registered", exception.getMessage());

        verify(userRepository).existsByUsername("basem");
        verify(userRepository).existsByEmail("basem@gmail.com");
        verify(roleRepository, never()).findByRoleName(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenDefaultRoleNotFound() {

        when(userRepository.existsByUsername("basem"))
                .thenReturn(false);

        when(userRepository.existsByEmail("basem@gmail.com"))
                .thenReturn(false);

        when(roleRepository.findByRoleName("ROLE_USER"))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> authService.registerUser(
                        "basem",
                        "basem@gmail.com",
                        "123456",
                        "Basem",
                        "Emad",
                        "12345678901234",
                        "01012345678"
                )
        );

        assertEquals(
                "Default role ROLE_USER not found in the system",
                exception.getMessage()
        );

        verify(userRepository).existsByUsername("basem");
        verify(userRepository).existsByEmail("basem@gmail.com");
        verify(roleRepository).findByRoleName("ROLE_USER");
        verify(userRepository, never()).save(any(User.class));
    }
}