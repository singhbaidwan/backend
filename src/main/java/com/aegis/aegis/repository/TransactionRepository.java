package com.aegis.aegis.repository;

import com.aegis.aegis.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    Page<Transaction> findByCustomerIdAndTsBetweenOrderByTsDesc(String customerId, Instant from, Instant to, Pageable pageable);

    List<Transaction> findByIdIn(List<String> ids);
    Page<Transaction> findByCustomerIdOrderByTsDesc(String customerId, Pageable pageable);

}
