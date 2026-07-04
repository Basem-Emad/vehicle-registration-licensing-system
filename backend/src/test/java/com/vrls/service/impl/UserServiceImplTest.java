package com.vrls.service.impl;

import com.vrls.entity.User;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.exception.UnauthorizedException;
import com.vrls.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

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
        when(authentication.getPrincipal()).thenReturn("basem");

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
        when(authentication.getPrincipal()).thenReturn("basem");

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
    void shouldThrowUnauthorizedExceptionWhenPrincipalIsNotString() {

        SecurityContext securityContext = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(new Object());

        SecurityContextHolder.setContext(securityContext);

        assertThrows(
                UnauthorizedException.class,
                () -> userService.getCurrentUser()
        );

        verify(userRepository, never()).findByUsername(anyString());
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
}