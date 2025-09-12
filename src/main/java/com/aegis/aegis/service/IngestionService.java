package com.aegis.aegis.service;

import com.aegis.aegis.dto.TransactionDTO;
import com.aegis.aegis.dto.IngestResponseDTO;
import com.aegis.aegis.model.Geo;
import com.aegis.aegis.model.IngestRequest;
import com.aegis.aegis.model.Transaction;
import com.aegis.aegis.repository.IngestRequestRepository;
import com.aegis.aegis.repository.TransactionRepository;
import com.aegis.aegis.util.RedactionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class IngestionService {

    private final TransactionRepository txRepo;
    private final IngestRequestRepository ingestRepo;

    @Autowired
    public IngestionService(TransactionRepository txRepo, IngestRequestRepository ingestRepo) {
        this.txRepo = txRepo;
        this.ingestRepo = ingestRepo;
    }

    @Transactional
    public IngestResponseDTO ingest(List<TransactionDTO> input, Optional<String> idempotencyKeyOpt) {
        String idempotencyKey = idempotencyKeyOpt.orElse(null);
        if (idempotencyKey != null) {
            Optional<IngestRequest> existing = ingestRepo.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                IngestRequest r = existing.get();
                return new IngestResponseDTO(true, r.getAcceptedCount(), r.getId());
            }
        }

        // collect IDs and check which already exist (batch)
        List<String> ids = input.stream().map(TransactionDTO::getId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Transaction> existing = txRepo.findByIdIn(ids);
        Set<String> existingIds = existing.stream().map(Transaction::getId).collect(Collectors.toSet());

        List<Transaction> toSave = new ArrayList<>();
        for (TransactionDTO dto : input) {
            if (dto.getId() == null) continue; // skip malformed
            if (existingIds.contains(dto.getId())) continue; // dedupe by txn id
            try {
                Transaction t = new Transaction();
                t.setId(dto.getId());
                t.setCustomerId(dto.getCustomerId());
                t.setCardId(dto.getCardId());
                t.setMcc(dto.getMcc());
                t.setMerchant(dto.getMerchant());
                t.setAmount(dto.getAmount() == null ? BigDecimal.ZERO : dto.getAmount());
                t.setCurrency(dto.getCurrency());
                // parse timestamp
                Instant ts = Instant.parse(dto.getTs());
                t.setTs(ts);
                t.setDeviceId(dto.getDeviceId());
                if (dto.getGeo() != null) {
                    Geo g = new Geo(dto.getGeo().getLat(), dto.getGeo().getLon(), dto.getGeo().getCountry());
                    t.setGeo(g);
                }
                toSave.add(t);
            } catch (DateTimeParseException ex) {
                // skip bad ts — we could also collect errors; keep simple
            }
        }

        txRepo.saveAll(toSave);

        UUID requestId = UUID.randomUUID();
        IngestRequest r = new IngestRequest(requestId, idempotencyKey, Instant.now(), toSave.size());
        ingestRepo.save(r);

        // Logging: redact any sensitive-looking strings (defensive)
        String logMsg = String.format("Ingested %d transactions (idempotency=%s, requestId=%s)",
                toSave.size(), RedactionUtils.redact(idempotencyKey), requestId);
        System.out.println(logMsg);

        return new IngestResponseDTO(true, toSave.size(), requestId);
    }
}