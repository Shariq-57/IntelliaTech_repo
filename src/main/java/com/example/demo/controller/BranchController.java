package com.example.demo.controller;

import com.example.demo.constants.ApiRoutes;
import com.example.demo.constants.PaginationConstants;
import com.example.demo.constants.SuccessMessages;
import com.example.demo.dto.request.BranchRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.BranchResponse;
import com.example.demo.enums.BranchStatus;
import com.example.demo.service.interfaces.BranchService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiRoutes.BRANCHES)
@RequiredArgsConstructor
@SecurityRequirement(name = "basicAuth")
public class BranchController {

    private final BranchService branchService;

    @PostMapping
    public ResponseEntity<ApiResponse<BranchResponse>> createBranch(
            @Valid @RequestBody BranchRequest request) {
        BranchResponse response = branchService.createBranch(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, SuccessMessages.BRANCH_CREATED, HttpStatus.CREATED));
    }

    @GetMapping(ApiRoutes.BRANCH_BY_ID)
    public ResponseEntity<ApiResponse<BranchResponse>> getBranchById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                branchService.getBranchById(id), SuccessMessages.BRANCH_FETCHED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<BranchResponse>>> getBranches(
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_NUMBER + "") int page,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = PaginationConstants.DEFAULT_SORT_DIR) String sortDir,
            @RequestParam(required = false) BranchStatus status,
            @RequestParam(required = false) String name
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                branchService.getBranches(page, size, sortBy, sortDir, status, name),
                SuccessMessages.BRANCH_FETCHED));
    }

    @PutMapping(ApiRoutes.BRANCH_BY_ID)
    public ResponseEntity<ApiResponse<BranchResponse>> updateBranch(
            @PathVariable Long id,
            @Valid @RequestBody BranchRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                branchService.updateBranch(id, request), SuccessMessages.BRANCH_UPDATED));
    }

    @PatchMapping(ApiRoutes.BRANCH_STATUS_UPDATE)
    public ResponseEntity<ApiResponse<Void>> updateBranchStatus(
            @PathVariable Long id,
            @RequestParam BranchStatus status) {
        branchService.updateBranchStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Branch status updated successfully"));
    }

    @DeleteMapping(ApiRoutes.BRANCH_BY_ID)
    public ResponseEntity<ApiResponse<Void>> deleteBranch(@PathVariable Long id) {
        branchService.deleteBranch(id);
        return ResponseEntity.ok(ApiResponse.success(SuccessMessages.BRANCH_DELETED));
    }
}