package com.ecommerce.user.service;

import com.ecommerce.user.dto.CreateUserRequest;
import com.ecommerce.user.dto.UserResponse;
import java.util.List;

public interface UserService {
    UserResponse addUser(CreateUserRequest request);

    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    void updateUser(Long id, CreateUserRequest request);

    void removeUser(Long id);
}
