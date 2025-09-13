package com.aegis.aegis.service;


import com.aegis.aegis.dto.Decision;
import com.aegis.aegis.dto.TraceStep;
import com.aegis.aegis.model.Trace;
import com.aegis.aegis.model.Transaction;
import com.aegis.aegis.repository.TraceRepository;
import com.aegis.aegis.repository.TransactionRepository;
import com.aegis.aegis.util.RedactionUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class FraudOrchestratorService {

    private final TransactionRepository txRepo;
    private final TraceRepository traceRepo;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    // simple metrics (in-memory for demo)
    private final AtomicInteger triageRuns = new AtomicInteger();
    private final AtomicInteger fallbackCount = new AtomicInteger();

    public FraudOrchestratorService(TransactionRepository txRepo,
                                    TraceRepository traceRepo,
                                    ObjectMapper objectMapper) {
        this.txRepo = txRepo;
        this.traceRepo = traceRepo;
        this.objectMapper = objectMapper;
    }


    public SseEmitter startTriage(String customerId, String suspectTxnId) {
        triageRuns.incrementAndGet();
        SseEmitter emitter = new SseEmitter(10_000L); // 10s overall budget by default
        executor.submit(() -> runPlan(emitter, customerId, suspectTxnId));
        return emitter;
    }

    private void runPlan(SseEmitter emitter, String customerId, String suspectTxnId) {
        UUID traceId = UUID.randomUUID();
        Trace trace = new Trace();
        trace.setId(traceId);
        trace.setCustomerId(customerId);
        trace.setSuspectTxnId(suspectTxnId);
        trace.setStartedAt(Instant.now());

        List<TraceStep> steps = new ArrayList<>();
        try {
            sendEvent(emitter, "plan_built", Map.of("plan", List.of(
                    "getProfile","getRecentTransactions","riskSignals","kbLookup","decide","proposeAction"
            )));

            // Step: getProfile (quick)
            TraceStep profileStep = runStep("getProfile", () -> {
                Map<String,Object> out = new HashMap<>();
                // profile: minimal - name masked from customers table not yet implemented; return id only
                out.put("customerId", customerId);
                out.put("note", "profile_loaded");
                return out;
            }, 200);
            steps.add(profileStep);
            sendEvent(emitter, "tool_update", profileStep);

            // Step: getRecentTransactions
            TraceStep recentStep = runStep("getRecentTransactions", () -> {
                Map<String,Object> out = new HashMap<>();
                List<Transaction> txns = txRepo.findAll();
                List<Map<String,Object>> found = new ArrayList<>();
                for (Transaction t : txns) {
                    if (customerId.equals(t.getCustomerId())) {
                        Map<String,Object> m = new HashMap<>();
                        m.put("id", RedactionUtils.redact(t.getId()));
                        m.put("merchant", t.getMerchant());
                        m.put("amount", t.getAmount());
                        m.put("ts", t.getTs().toString());
                        found.add(m);
                    }
                }
                out.put("count", found.size());
                out.put("transactions", found);
                return out;
            }, 300);
            steps.add(recentStep);
            sendEvent(emitter, "tool_update", recentStep);

            // Step: riskSignals (simulate possible timeout)
            TraceStep riskStep;
            if ("txn_timeout".equals(suspectTxnId)) {
                // simulate a timeout/failure
                riskStep = runStepWithFailure("riskSignals", () -> {
                    // not reached
                    return Map.of("score", 0.0);
                }, 1200, emitter); // exceed 1s budget to trigger fallback
            } else {
                riskStep = runStep("riskSignals", () -> {
                    Map<String,Object> out = new HashMap<>();
                    // simple rule-based scoring
                    double score = 0.0;
                    List<String> reasons = new ArrayList<>();
                    // if suspect txn amount > 5000 -> +0.6
                    Optional<Transaction> suspect = txRepo.findById(suspectTxnId);
                    if (suspect.isPresent()) {
                        Transaction s = suspect.get();
                        double amt = s.getAmount() == null ? 0.0 : s.getAmount().doubleValue();
                        if (Math.abs(amt) > 5000) { score += 0.6; reasons.add("high_amount"); }
                        // device change: check if other txns exist with different deviceId
                        long distinctDevices = txRepo.findAll().stream()
                                .filter(t -> customerId.equals(t.getCustomerId()))
                                .map(Transaction::getDeviceId)
                                .filter(Objects::nonNull)
                                .distinct().count();
                        if (distinctDevices > 1) { score += 0.2; reasons.add("device_change"); }
                        // geo anomaly: simple heuristic - if merchant is ATM and geo present treat as cash
                        if ("6011".equals(s.getMcc())) { score += 0.1; reasons.add("mcc_6011"); }
                    } else {
                        score += 0.1;
                        reasons.add("txn_not_found");
                    }
                    out.put("score", score);
                    out.put("reasons", reasons);
                    return out;
                }, 400);
            }
            steps.add(riskStep);
            sendEvent(emitter, "tool_update", riskStep);

            // If risk tool had fallback signal, cap behavior
            boolean usedFallback = "fallback".equals(riskStep.getStatus());
            if (usedFallback) fallbackCount.incrementAndGet();

            // Step: kbLookup (quick)
            TraceStep kbStep = runStep("kbLookup", () -> {
                Map<String,Object> out = new HashMap<>();
                // local KB: for demo include a canned doc reference
                out.put("results", List.of(Map.of("docId","kb_disputes","anchor","#kb_disputes","extract","How disputes work")));
                return out;
            }, 150);
            steps.add(kbStep);
            sendEvent(emitter, "tool_update", kbStep);

            // Step: decide (aggregate signals)
            TraceStep decideStep = runStep("decide", () -> {
                Map<String,Object> out = new HashMap<>();
                double score = 0.0;
                List<String> reasons = new ArrayList<>();
                // read previous risk output
                Object riskOutObj = riskStep.getOutput();
                if (riskOutObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String,Object> riskOut = (Map<String,Object>) riskOutObj;
                    Object sc = riskOut.get("score");
                    if (sc instanceof Number) score = ((Number) sc).doubleValue();
                    Object rs = riskOut.get("reasons");
                    if (rs instanceof List) {
                        @SuppressWarnings("unchecked")
                        List<String> rlist = (List<String>) rs;
                        reasons.addAll(rlist);
                    }
                }
                String risk = "low";
                String recommended = "none";
                if (score >= 0.75) { risk = "high"; recommended = "freeze"; }
                else if (score >= 0.4) { risk = "medium"; recommended = "contact"; }
                else { risk = "low"; recommended = "none"; }
                Decision d = new Decision();
                d.setScore(score);
                d.setRisk(risk);
                d.setReasons(reasons);
                d.setRecommendedAction(recommended);
                out.put("decision", d);
                return out;
            }, 200);
            steps.add(decideStep);
            sendEvent(emitter, "tool_update", decideStep);

            // Step: proposeAction
            TraceStep propStep = runStep("proposeAction", () -> {
                Map<String,Object> out = new HashMap<>();
                @SuppressWarnings("unchecked")
                Map<String,Object> decObj = (Map<String,Object>) decideStep.getOutput();
                Decision d = (Decision) decObj.get("decision");
                out.put("recommendedAction", d.getRecommendedAction());
                out.put("risk", d.getRisk());
                out.put("score", d.getScore());
                return out;
            }, 100);
            steps.add(propStep);
            sendEvent(emitter, "tool_update", propStep);

            // finalize decision event
            Map<String,Object> finalPayload = Map.of(
                    "traceId", traceId.toString(),
                    "steps", steps,
                    "usedFallback", usedFallback,
                    "decision", ((Map<String,Object>)decideStep.getOutput()).get("decision")
            );
            sendEvent(emitter, "decision_finalized", finalPayload);

            // persist trace (serialize steps)
            String traceJson = objectMapper.writeValueAsString(Map.of("steps", steps, "final", finalPayload));
            trace.setTraceJson(RedactionUtils.redact(traceJson));
            trace.setFinishedAt(Instant.now());
            Decision finalDecision = (Decision)((Map<String,Object>)decideStep.getOutput()).get("decision");
            trace.setDecision(finalDecision.getRecommendedAction());
            traceRepo.save(trace);

            emitter.complete();
        } catch (Exception ex) {
            try {
                sendEvent(emitter, "error", Map.of("message", "internal_error"));
            } catch (Exception e) {}
            emitter.completeWithError(ex);
        }
    }

    private TraceStep runStep(String name, Callable<Map<String,Object>> fn, long simulatedMs) {
        TraceStep step = new TraceStep();
        step.setName(name);
        step.setStartedAt(Instant.now());
        long start = System.currentTimeMillis();
        try {
            // enforce per-tool timeout: 1s
            Future<Map<String,Object>> f = Executors.newSingleThreadExecutor().submit(fn);
            Map<String,Object> out = f.get(1, TimeUnit.SECONDS);
            step.setOutput(out);
            step.setStatus("ok");
        } catch (TimeoutException te) {
            step.setStatus("fallback");
            step.setOutput(Map.of("error", "timeout"));
        } catch (Exception e) {
            step.setStatus("error");
            step.setOutput(Map.of("error", e.getMessage()));
        }
        long end = System.currentTimeMillis();
        step.setDurationMs(end - start);
        step.setFinishedAt(Instant.ofEpochMilli(end));
        return step;
    }

    private TraceStep runStepWithFailure(String name, Callable<Map<String,Object>> fn, long simulatedMs, SseEmitter emitter) {
        // Simulate a tool that exceeds its timeout → cause fallback
        TraceStep step = new TraceStep();
        step.setName(name);
        step.setStartedAt(Instant.now());
        long start = System.currentTimeMillis();
        try {
            // sleep to force timeout
            Thread.sleep(simulatedMs);
            step.setStatus("error");
            step.setOutput(Map.of("error", "simulated_timeout"));
        } catch (InterruptedException ie) {
            step.setStatus("error");
            step.setOutput(Map.of("error", "interrupted"));
        }
        long end = System.currentTimeMillis();
        step.setDurationMs(end - start);
        step.setFinishedAt(Instant.ofEpochMilli(end));
        // emit fallback_triggered
        try {
            sendEvent(emitter, "fallback_triggered", Map.of("tool", name, "reason", "timeout"));
        } catch (Exception ignored) {}
        return step;
    }

    private void sendEvent(SseEmitter emitter, String eventName, Object payload) throws Exception {
        // JSON-serialize payload (redact before sending)
        String json = objectMapper.writeValueAsString(payload);
        json = RedactionUtils.redact(json);
        SseEmitter.SseEventBuilder builder = SseEmitter.event()
                .name(eventName)
                .data(json, MediaType.APPLICATION_JSON)
                .id(UUID.randomUUID().toString())
                .reconnectTime(1500);
        emitter.send(builder);
    }

    // simple getters for metrics (for debug)
    public int getTriageRuns() { return triageRuns.get(); }
    public int getFallbackCount() { return fallbackCount.get(); }
}