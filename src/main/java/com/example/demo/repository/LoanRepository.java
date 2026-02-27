package com.example.demo.repository;

import com.example.demo.entity.Loan;
import com.example.demo.enums.LoanStatus;
import com.example.demo.enums.LoanType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long>,
        JpaSpecificationExecutor<Loan> {

    @EntityGraph(attributePaths = {"customer", "approvedBy"})
    Optional<Loan> findById(Long id);

    @EntityGraph(attributePaths = {"customer", "approvedBy"})
    Optional<Loan> findByLoanNumber(String loanNumber);

    @EntityGraph(attributePaths = {"customer", "approvedBy"})
    Page<Loan> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "approvedBy"})
    Page<Loan> findByStatus(LoanStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "approvedBy"})
    Page<Loan> findByType(LoanType type, Pageable pageable);

    List<Loan> findByCustomerId(Long customerId);

    @EntityGraph(attributePaths = {"customer", "approvedBy"})
    Page<Loan> findByStatusAndType(LoanStatus status, LoanType type, Pageable pageable);
}