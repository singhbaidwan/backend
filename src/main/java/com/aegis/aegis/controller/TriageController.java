package com.aegis.aegis.controller;

import com.aegis.aegis.dto.TriageRequest;
import com.aegis.aegis.service.FraudOrchestratorService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api")
public class TriageController {

    private final FraudOrchestratorService orchestrator;

    public TriageController(FraudOrchestratorService orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping(value = "/triage", consumes = "application/json", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter triage(@RequestBody TriageRequest req) {
        // basic validation
        if (req.getCustomerId() == null || req.getSuspectTxnId() == null) {
            SseEmitter emitter = new SseEmitter();
            try {
                emitter.send(SseEmitter.event().name("error").data("{\"message\":\"missing_fields\"}"));
            } catch (Exception ignored) {}
            emitter.complete();
            return emitter;
        }
        return orchestrator.startTriage(req.getCustomerId(), req.getSuspectTxnId());
    }
}
