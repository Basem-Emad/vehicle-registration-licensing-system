package com.vrls.dto.response;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {

    private Long id;

    private String username;

    private String email;

    private String firstName;

    private String lastName;

    private String nationalId;

    private String phoneNumber;

    private Set<String> roles;

    private Boolean enabled;
}