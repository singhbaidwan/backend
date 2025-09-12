package com.aegis.aegis.controller;

import com.aegis.aegis.dto.IngestResponseDTO;
import com.aegis.aegis.dto.TransactionDTO;
import com.aegis.aegis.service.IngestionService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ingest")
public class IngestController {

    private final IngestionService ingestionService;

    public IngestController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping(path = "/transactions", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public IngestResponseDTO ingestTransactions(
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody @Valid List<TransactionDTO> txns) {

        return ingestionService.ingest(txns, Optional.ofNullable(idempotencyKey));
    }
}
