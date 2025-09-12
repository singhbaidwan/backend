package com.aegis.aegis.controller;

import com.aegis.aegis.model.Transaction;
import com.aegis.aegis.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Optional;

@RestController
@RequestMapping("/api/customer")
public class TransactionController {

    private final TransactionService txService;

    public TransactionController(TransactionService txService) {
        this.txService = txService;
    }

    @GetMapping("/{id}/transactions")
    public Page<Transaction> getTransactions(
            @PathVariable("id") String customerId,
            @RequestParam(value = "from", required = false) String fromIso,
            @RequestParam(value = "to", required = false) String toIso,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {

        Optional<Instant> from = Optional.empty();
        Optional<Instant> to = Optional.empty();
        try {
            if (fromIso != null && !fromIso.isBlank()) from = Optional.of(Instant.parse(fromIso));
            if (toIso != null && !toIso.isBlank()) to = Optional.of(Instant.parse(toIso));
        } catch (Exception ex) {
            // ignore parse errors — service will default to 90 days
        }

        return txService.getTransactions(customerId, from, to, page, size);
    }
}

