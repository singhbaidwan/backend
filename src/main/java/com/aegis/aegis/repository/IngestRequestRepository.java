package com.aegis.aegis.repository;

import com.aegis.aegis.model.IngestRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IngestRequestRepository extends JpaRepository<IngestRequest, UUID> {
    Optional<IngestRequest> findByIdempotencyKey(String key);
}

