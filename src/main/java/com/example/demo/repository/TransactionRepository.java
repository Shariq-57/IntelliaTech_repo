package com.example.demo.repository;

import com.example.demo.entity.Transaction;
import com.example.demo.enums.TransactionStatus;
import com.example.demo.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long>,
        JpaSpecificationExecutor<Transaction> {

    // Load all related entities
    @EntityGraph(attributePaths = {"sourceAccount", "targetAccount", "performedBy"})
    Optional<Transaction> findById(Long id);

    @EntityGraph(attributePaths = {"sourceAccount", "targetAccount", "performedBy"})
    Optional<Transaction> findByTransactionRef(String transactionRef);

    @EntityGraph(attributePaths = {"sourceAccount", "targetAccount", "performedBy"})
    Page<Transaction> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"sourceAccount", "targetAccount", "performedBy"})
    Page<Transaction> findByType(TransactionType type, Pageable pageable);

    @EntityGraph(attributePaths = {"sourceAccount", "targetAccount", "performedBy"})
    Page<Transaction> findByStatus(TransactionStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"sourceAccount", "targetAccount", "performedBy"})
    Page<Transaction> findBySourceAccountIdOrTargetAccountId(Long sourceAccountId, Long targetAccountId, Pageable pageable);
}