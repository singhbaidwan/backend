package com.aegis.aegis.service;

import com.aegis.aegis.model.Transaction;
import com.aegis.aegis.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository txRepo;

    public TransactionService(TransactionRepository txRepo) {
        this.txRepo = txRepo;
    }

    /**
     * Get transactions for a customer with optional from/to. Default: last 90 days.
     */
    public Page<Transaction> getTransactions(String customerId, Optional<Instant> fromOpt, Optional<Instant> toOpt, int page, int size) {
        Instant now = Instant.now();
        Instant to = toOpt.orElse(now.plus(365, ChronoUnit.DAYS)); // allow 1 year future
        Instant from = fromOpt.orElse(now.minus(180, ChronoUnit.DAYS)); // 6 months back
        PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ts"));
        return txRepo.findByCustomerIdAndTsBetweenOrderByTsDesc(customerId, from, to, pr);
    }
}
