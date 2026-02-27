package com.example.demo.service.interfaces;

import com.example.demo.dto.request.UserRequest;
import com.example.demo.dto.response.UserResponse;
import org.springframework.data.domain.Page;

public interface UserService {

    UserResponse createUser(UserRequest request);

    UserResponse getUserById(Long id);

    UserResponse getUserByEmail(String email);

    Page<UserResponse> getAllUsers(int page, int size, String sortBy, String sortDir);

    UserResponse updateUser(Long id, UserRequest request);

    Page<UserResponse> getUsers(int page, int size, String sortBy, String sortDir,
                                String role, String firstName);

    void deleteUser(Long id);

    void activateUser(Long id);

    void deactivateUser(Long id);
}
