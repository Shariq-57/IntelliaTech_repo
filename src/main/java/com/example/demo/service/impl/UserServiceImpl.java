package com.example.demo.service.impl;

import com.example.demo.constants.ErrorMessages;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.dto.request.UserRequest;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        log.info("Creating user with email: {}", request.email());

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.USER_EMAIL_EXISTS, request.email())
            );
        }

        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.USER_PHONE_EXISTS, request.phoneNumber())
            );
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .role(request.role())
                .isActive(true)
                .build();

        User saved = userRepository.save(user);
        log.info("User created successfully with id: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Override
    public UserResponse getUserById(Long id) {
        log.info("Fetching user with id: {}", id);
        return userRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "id", id)
                ));
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        log.info("Fetching user with email: {}", email);
        return userRepository.findByEmail(email)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "email", email)
                ));
    }

    @Override
    public Page<UserResponse> getAllUsers(int page, int size, String sortBy, String sortDir) {
        log.info("Fetching all users — page: {}, size: {}", page, size);

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return userRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        log.info("Updating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "id", id)
                ));

        // If email is changed, check duplicate
        if (!user.getEmail().equals(request.email()) &&
                userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.USER_EMAIL_EXISTS, request.email())
            );
        }

        // If phone is changed, check duplicate
        if (!user.getPhoneNumber().equals(request.phoneNumber()) &&
                userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.USER_PHONE_EXISTS, request.phoneNumber())
            );
        }

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setRole(request.role());

        // Update password only if provided
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        User updated = userRepository.save(user);
        log.info("User updated successfully with id: {}", updated.getId());
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        log.info("Soft deleting user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "id", id)));

        user.setDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setActive(false);

        userRepository.save(user);
        log.info("User soft deleted with id: {}", id);
    }

    @Override
    @Transactional
    public void activateUser(Long id) {
        log.info("Activating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "id", id)
                ));

        user.setActive(true);
        userRepository.save(user);
        log.info("User activated successfully with id: {}", id);
    }

    @Override
    @Transactional
    public void deactivateUser(Long id) {
        log.info("Deactivating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.USER_NOT_FOUND, "id", id)
                ));

        user.setActive(false);
        userRepository.save(user);
        log.info("User deactivated successfully with id: {}", id);
    }

    @Override
    public Page<UserResponse> getUsers(int page, int size, String sortBy, String sortDir,
                                       String role, String firstName) {

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // No filters
        if ((role == null || role.isBlank()) && (firstName == null || firstName.isBlank())) {
            return userRepository.findAll(pageable).map(this::mapToResponse);
        }

        // Use Specification for flexible filters
        return userRepository.findAll((root, query, cb) -> {
            var p = cb.conjunction();

            if (role != null && !role.isBlank()) {
                p = cb.and(p, cb.equal(root.get("role"), role));
                // If role is enum/entity, adjust accordingly
            }

            if (firstName != null && !firstName.isBlank()) {
                String like = "%" + firstName.toLowerCase() + "%";
                p = cb.and(p, cb.or(
                        cb.like(cb.lower(root.get("firstName")), like),
                        cb.like(cb.lower(root.get("lastName")), like),
                        cb.like(cb.lower(root.get("email")), like)
                ));
            }

            return p;
        }, pageable).map(this::mapToResponse);
    }

    // Mapper
    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}