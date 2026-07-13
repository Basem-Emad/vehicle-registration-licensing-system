package com.vrls.service;

import com.vrls.dto.response.UserResponseDTO;
import com.vrls.entity.User;
import org.springframework.data.domain.Page;

public interface UserService {

    User getCurrentUser();

    User getUserById(Long id);

    Page<UserResponseDTO> getAllUsers(
            int page,
            int size
    );

    UserResponseDTO getCurrentUserProfile();

    UserResponseDTO getUserProfile(Long id);
}