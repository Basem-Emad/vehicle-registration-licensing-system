package com.vrls.service.impl;

import com.vrls.config.JwtTokenProvider;
import com.vrls.dto.request.LoginRequest;
import com.vrls.dto.request.RegisterRequest;
import com.vrls.dto.response.AuthResponse;
import com.vrls.entity.Role;
import com.vrls.entity.User;
import com.vrls.exception.DuplicateResourceException;
import com.vrls.exception.InvalidCredentialsException;
import com.vrls.exception.ResourceNotFoundException;
import com.vrls.exception.UnauthorizedException;
import com.vrls.repository.RoleRepository;
import com.vrls.repository.UserRepository;
import com.vrls.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is disabled");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        Set<String> roles = user.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toSet());

        String token = jwtTokenProvider.generateTokenFromUsername(user.getUsername(), roles);

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .accessToken(token)
                .roles(roles)
                .expiresIn(86400000L)
                .build();
    }

    @Override
    @Transactional
    public void registerUser(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered");
        }

        Role defaultRole = roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Default role ROLE_USER not found in the system"));

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .nationalId(request.getNationalId())
                .phoneNumber(request.getPhoneNumber())
                .isActive(true)
                .isEmailVerified(false)
                .roles(Set.of(defaultRole))
                .build();

        userRepository.save(user);
    }
}