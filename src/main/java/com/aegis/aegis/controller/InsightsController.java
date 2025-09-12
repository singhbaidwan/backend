package com.aegis.aegis.controller;

import com.aegis.aegis.dto.InsightsSummaryDTO;
import com.aegis.aegis.service.InsightsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insights")
public class InsightsController {

    private final InsightsService insightsService;

    public InsightsController(InsightsService insightsService) {
        this.insightsService = insightsService;
    }

    @GetMapping("/{customerId}/summary")
    public InsightsSummaryDTO getSummary(@PathVariable String customerId) {
        return insightsService.getSummary(customerId);
    }
}

