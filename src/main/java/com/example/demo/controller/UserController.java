package com.example.demo.controller;

import com.example.demo.constants.ApiRoutes;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.constants.SuccessMessages;
import com.example.demo.dto.request.UserRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.enums.UserStatus;
import com.example.demo.service.interfaces.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.USERS)
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.USER_CREATED, HttpStatus.CREATED));
    }

    @GetMapping(ApiRoutes.USER_BY_ID)
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getUserById(id), SuccessMessages.USER_FETCHED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER + "") int page,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIR) String sortDir,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String name
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getUsers(page, size, sortBy, sortDir, role, name),
                SuccessMessages.USER_FETCHED));
    }

    @PutMapping(ApiRoutes.USER_BY_ID)
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.updateUser(id, request), SuccessMessages.USER_UPDATED));
    }

    @DeleteMapping(ApiRoutes.USER_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.USER_DELETED));
    }

    @PatchMapping(ApiRoutes.USER_ACTIVATE)
    public ResponseEntity<ApiResponse<Void>> activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.USER_ACTIVATED));
    }

    @PatchMapping(ApiRoutes.USER_DEACTIVATE)
    public ResponseEntity<ApiResponse<Void>> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.USER_DEACTIVATED));
    }
}