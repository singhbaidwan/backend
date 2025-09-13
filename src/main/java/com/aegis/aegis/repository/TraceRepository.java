package com.aegis.aegis.repository;

import com.aegis.aegis.model.Trace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TraceRepository extends JpaRepository<Trace, UUID> {
}