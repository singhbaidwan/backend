package com.aegis.aegis.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "triage_traces")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Trace {

    @Id
    private UUID id;

    private String customerId;
    private String suspectTxnId;
    private Instant startedAt;
    private Instant finishedAt;
    private String decision; // e.g., "FROZEN" / "CONTACT" / "NO_ACTION"
    @Lob
    private String traceJson; // full human-readable trace
}

