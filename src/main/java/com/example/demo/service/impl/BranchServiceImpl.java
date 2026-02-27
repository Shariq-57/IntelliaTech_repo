package com.example.demo.service.impl;

import com.example.demo.constants.ErrorMessages;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.dto.request.BranchRequest;
import com.example.demo.dto.response.BranchResponse;
import com.example.demo.entity.Branch;
import com.example.demo.entity.User;
import com.example.demo.enums.BranchStatus;
import com.example.demo.enums.UserStatus;
import com.example.demo.exception.AccountNotActiveException;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.BranchRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.interfaces.BranchService;
import com.example.demo.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public BranchResponse createBranch(BranchRequest request) {
        log.info("Creating branch: {}", request.branchName());

        if (branchRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.BRANCH_EMAIL_EXISTS, request.email()));
        }
        if (branchRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    String.format(ErrorMessages.BRANCH_PHONE_EXISTS, request.phoneNumber()));
        }

        Branch branch = Branch.builder()
                .branchCode(CodeGenerator.generateBranchCode())
                .branchName(request.branchName())
                .phoneNumber(request.phoneNumber())
                .email(request.email())
                .status(BranchStatus.ACTIVE)
                .address(request.address())
                .build();

        // Manager is optional
        if (request.managerId() != null) {
            User manager = userRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            String.format(ErrorMessages.USER_NOT_FOUND, "id", request.managerId())));
            branch.setManager(manager);

            if (!manager.isActive()) {
                throw new AccountNotActiveException(String.format("Inactive user cannot be approve the loan", "id", manager.isActive()));
            }


        }

        Branch saved = branchRepository.save(branch);
        log.info("Branch created with code: {}", saved.getBranchCode());
        return mapToResponse(saved);
    }

    @Override
    public BranchResponse getBranchById(Long id) {
        log.info("Fetching branch with id: {}", id);
        return branchRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.BRANCH_NOT_FOUND, "id", id)));
    }

    @Override
    @Transactional
    public BranchResponse updateBranch(Long id, BranchRequest request) {
        log.info("Updating branch with id: {}", id);

        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.BRANCH_NOT_FOUND, "id", id)));

        branch.setBranchName(request.branchName());
        branch.setPhoneNumber(request.phoneNumber());
        branch.setEmail(request.email());
        branch.setAddress(request.address());

        if (request.managerId() != null) {
            User manager = userRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            String.format(ErrorMessages.USER_NOT_FOUND, "id", request.managerId())));
            branch.setManager(manager);
        }

        Branch updated = branchRepository.save(branch);
        log.info("Branch updated successfully with id: {}", updated.getId());
        return mapToResponse(updated);
    }

    @Override
    public Page<BranchResponse> getBranches(int page, int size, String sortBy, String sortDir,
                                            BranchStatus status, String name) {

        log.info("Fetching branches — page: {}, size: {}, status: {}, name: {}", page, size, status, name);

        Sort sort = sortDir.equalsIgnoreCase(PaginationConstants.DEFAULT_SORT_DIR)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // No filters
        if (status == null && (name == null || name.isBlank())) {
            return branchRepository.findAll(pageable).map(this::mapToResponse);
        }

        // Both filters
        if (status != null && name != null && !name.isBlank()) {
            return branchRepository.findByStatusAndBranchNameContainingIgnoreCase(status, name, pageable)
                    .map(this::mapToResponse);
        }

        // Only status
        if (status != null) {
            return branchRepository.findByStatus(status, pageable)
                    .map(this::mapToResponse);
        }

        // Only name
        return branchRepository.findByBranchNameContainingIgnoreCase(name, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void deleteBranch(Long id) {
        log.info("Soft deleting branch with id: {}", id);

        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.BRANCH_NOT_FOUND, "id", id)));

        branch.setDeleted(true);
        branch.setDeletedAt(LocalDateTime.now());
        branch.setStatus(BranchStatus.INACTIVE);

        branchRepository.save(branch);
        log.info("Branch soft deleted with id: {}", id);
    }

    @Override
    @Transactional
    public void updateBranchStatus(Long id, BranchStatus status) {
        log.info("Updating branch status to: {} for id: {}", status, id);
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format(ErrorMessages.BRANCH_NOT_FOUND, "id", id)));
        branch.setStatus(status);
        branchRepository.save(branch);
        log.info("Branch status updated successfully");
    }

    private BranchResponse mapToResponse(Branch branch) {
        String managerName = branch.getManager() != null
                ? branch.getManager().getFirstName() + " " + branch.getManager().getLastName()
                : null;

        return new BranchResponse(
                branch.getId(),
                branch.getBranchCode(),
                branch.getBranchName(),
                branch.getPhoneNumber(),
                branch.getEmail(),
                branch.getStatus(),
                branch.getAddress(),
                managerName,
                branch.getCreatedAt()
        );
    }
}