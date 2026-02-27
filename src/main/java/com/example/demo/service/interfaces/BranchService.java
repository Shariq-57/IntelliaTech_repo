package com.example.demo.service.interfaces;

import com.example.demo.dto.request.BranchRequest;
import com.example.demo.dto.response.BranchResponse;
import com.example.demo.enums.BranchStatus;
import org.springframework.data.domain.Page;

public interface BranchService {

    BranchResponse createBranch(BranchRequest request);

    BranchResponse getBranchById(Long id);

    Page<BranchResponse> getBranches(int page, int size, String sortBy, String sortDir,
                                     BranchStatus status, String branchName);


    BranchResponse updateBranch(Long id, BranchRequest request);

    void deleteBranch(Long id);

    void updateBranchStatus(Long id, BranchStatus status);
}
