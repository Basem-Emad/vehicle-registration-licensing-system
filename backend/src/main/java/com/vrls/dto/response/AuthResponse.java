package com.vrls.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String accessToken;

    @Builder.Default
    private String tokenType = "Bearer";
    private Long expiresIn;
    private Set<String> roles;
}