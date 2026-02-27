package com.example.demo.repository;

import com.example.demo.entity.Customer;
import com.example.demo.enums.CustomerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long>, JpaSpecificationExecutor<Customer> {


    @Query(
            value = "SELECT * FROM customers WHERE id = :id",
            nativeQuery = true
    )
    Optional<Customer> findByIdIncludingDeleted(@Param("id") Long id);

    @Query(
            value = "SELECT * FROM customers WHERE is_deleted = 1",
            countQuery = "SELECT COUNT(*) FROM customers WHERE is_deleted = 1",
            nativeQuery = true
    )
    Page<Customer> findAllDeleted(Pageable pageable);

    Optional<Customer> findByCustomerCode(String customerCode);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByNationalId(String nationalId);


    Page<Customer> findByFirstNameContainingIgnoreCase(String firstName, Pageable pageable);

    Page<Customer> findByStatusAndFirstNameContainingIgnoreCase(CustomerStatus status, String firstName, Pageable pageable);

    Page<Customer> findByStatus(CustomerStatus status, Pageable pageable);
}