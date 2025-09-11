package com.aegis.aegis.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ingest_requests", indexes = {
        @Index(name = "idx_idempotency_key", columnList = "idempotency_key")
})
public class IngestRequest {

    @Id
    private UUID id;

    @Column(name = "idempotency_key", unique = true)
    private String idempotencyKey;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "accepted_count")
    private int acceptedCount;

    public IngestRequest() {}

    public IngestRequest(UUID id, String idempotencyKey, Instant createdAt, int acceptedCount) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
        this.acceptedCount = acceptedCount;
    }

    // getters & setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public int getAcceptedCount() { return acceptedCount; }
    public void setAcceptedCount(int acceptedCount) { this.acceptedCount = acceptedCount; }
}