package com.vrls.service.impl;

import com.vrls.entity.Role;
import com.vrls.entity.User;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.vrls.dto.response.UserResponseDTO;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;


    @Test
    void shouldGetCurrentUserSuccessfully() {

        User user = User.builder()
                .id(1L)
                .username("basem")
                .email("basem@gmail.com")
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("basem");

        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByUsername("basem"))
                .thenReturn(Optional.of(user));

        User result = userService.getCurrentUser();

        assertNotNull(result);
        assertEquals("basem", result.getUsername());

        verify(userRepository).findByUsername("basem");
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenCurrentUserDoesNotExist() {

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("basem");

        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByUsername("basem"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getCurrentUser()
        );

        verify(userRepository).findByUsername("basem");
    }

    @Test
    void shouldGetUserByIdSuccessfully() {

        Long userId = 1L;

        User user = User.builder()
                .id(userId)
                .username("basem")
                .email("basem@gmail.com")
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        User result = userService.getUserById(userId);

        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("basem", result.getUsername());

        verify(userRepository).findById(userId);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenUserDoesNotExist() {

        Long userId = 1L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(userId)
        );

        verify(userRepository).findById(userId);
    }

    @Test
    void shouldGetAllUsersSuccessfully() {

        Role role = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("basem")
                .email("basem@gmail.com")
                .firstName("Basem")
                .lastName("Emad")
                .nationalId("30201011234567")
                .phoneNumber("01000000000")
                .isActive(true)
                .roles(Set.of(role))
                .build();

        when(userRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        Page<UserResponseDTO> response =
                userService.getAllUsers(0, 10);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals("basem", response.getContent().get(0).getUsername());
        assertTrue(response.getContent().get(0).getRoles().contains("ROLE_USER"));

        verify(userRepository).findAll(any(Pageable.class));
    }

    @Test
    void shouldGetCurrentUserProfileSuccessfully() {

        Role role = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        User user = User.builder()
                .id(1L)
                .username("basem")
                .email("basem@gmail.com")
                .isActive(true)
                .roles(Set.of(role))
                .build();

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("basem");

        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByUsername("basem"))
                .thenReturn(Optional.of(user));

        UserResponseDTO response =
                userService.getCurrentUserProfile();

        assertNotNull(response);
        assertEquals("basem", response.getUsername());
        assertEquals("basem@gmail.com", response.getEmail());

        verify(userRepository).findByUsername("basem");
    }

    @Test
    void shouldGetUserProfileSuccessfully() {

        Long userId = 1L;

        Role role = Role.builder()
                .id(1L)
                .roleName("ROLE_USER")
                .build();

        User user = User.builder()
                .id(userId)
                .username("basem")
                .email("basem@gmail.com")
                .isActive(true)
                .roles(Set.of(role))
                .build();

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        UserResponseDTO response =
                userService.getUserProfile(userId);

        assertNotNull(response);
        assertEquals("basem", response.getUsername());

        verify(userRepository).findById(userId);
    }

    @Test
    void shouldThrowResourceNotFoundWhenGettingProfileOfUnknownUser() {

        Long userId = 1L;

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserProfile(userId)
        );

        verify(userRepository).findById(userId);
    }
}
