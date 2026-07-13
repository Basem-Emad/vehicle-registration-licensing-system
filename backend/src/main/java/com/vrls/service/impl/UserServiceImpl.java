package com.vrls.service.impl;

import com.vrls.dto.response.UserResponseDTO;
import com.vrls.entity.Role;
import com.vrls.entity.User;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.exception.UnauthorizedException;
import com.vrls.repository.UserRepository;
import com.vrls.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Set;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getAllUsers(
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size);

        return userRepository
                .findAll(pageable)
                .map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getCurrentUserProfile() {

        return mapToResponseDTO(
                getCurrentUser()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserProfile(Long id) {

        return mapToResponseDTO(
                getUserById(id)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with username: " + username));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private UserResponseDTO mapToResponseDTO(User user) {

        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());

        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .nationalId(user.getNationalId())
                .phoneNumber(user.getPhoneNumber())
                .roles(roles)
                .enabled(user.isActive())
                .build();
    }
}