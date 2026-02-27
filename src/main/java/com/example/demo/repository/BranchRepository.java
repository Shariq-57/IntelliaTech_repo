package com.example.demo.repository;

import com.example.demo.entity.Branch;
import com.example.demo.enums.BranchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long>, JpaSpecificationExecutor<Branch> {

    // load branch with manager
    @EntityGraph(attributePaths = {"manager"})
    Optional<Branch> findById(Long id);

    @EntityGraph(attributePaths = {"manager"})
    Page<Branch> findByBranchNameContainingIgnoreCase(String branchName, Pageable pageable);

    @EntityGraph(attributePaths = {"manager"})
    Page<Branch> findByStatusAndBranchNameContainingIgnoreCase(BranchStatus status, String branchName, Pageable pageable);

    @EntityGraph(attributePaths = {"manager"})
    Page<Branch> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"manager"})
    Page<Branch> findByStatus(BranchStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"manager"})
    Optional<Branch> findByBranchCode(String branchCode);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByBranchCode(String branchCode);
}