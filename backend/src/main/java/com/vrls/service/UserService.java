package com.vrls.service;

import com.vrls.entity.User;

public interface UserService {
    User getCurrentUser();
    User getUserById(Long id);
}