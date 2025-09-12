package com.aegis.aegis.service;

import com.aegis.aegis.dto.InsightsSummaryDTO;
import com.aegis.aegis.model.Transaction;
import com.aegis.aegis.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InsightsService {

    private final TransactionRepository txRepo;

    @Autowired
    public InsightsService(TransactionRepository txRepo) {
        this.txRepo = txRepo;
    }

    public InsightsSummaryDTO getSummary(String customerId) {
        List<Transaction> txns = txRepo.findAll().stream()
                .filter(t -> t.getCustomerId().equals(customerId))
                .toList();

        // --- Top Merchants ---
        Map<String, BigDecimal> merchantTotals = txns.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getMerchant,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
        List<InsightsSummaryDTO.TopMerchant> topMerchants = merchantTotals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    InsightsSummaryDTO.TopMerchant tm = new InsightsSummaryDTO.TopMerchant();
                    tm.setMerchant(e.getKey());
                    tm.setTotal(e.getValue());
                    return tm;
                }).toList();

        // --- Categories (simplified: just use MCC as category) ---
        Map<String, BigDecimal> categoryTotals = txns.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getMcc,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
        List<InsightsSummaryDTO.CategorySummary> categories = categoryTotals.entrySet().stream()
                .map(e -> {
                    InsightsSummaryDTO.CategorySummary cs = new InsightsSummaryDTO.CategorySummary();
                    cs.setMcc(e.getKey());
                    cs.setCategory(mccToCategory(e.getKey())); // helper
                    cs.setTotal(e.getValue());
                    return cs;
                }).toList();

        // --- Monthly Trend ---
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM").withZone(java.time.ZoneOffset.UTC);
        Map<String, BigDecimal> monthlyTotals = txns.stream()
                .collect(Collectors.groupingBy(
                        t -> fmt.format(t.getTs()),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
        List<InsightsSummaryDTO.MonthlyTrend> monthlyTrend = monthlyTotals.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    InsightsSummaryDTO.MonthlyTrend mt = new InsightsSummaryDTO.MonthlyTrend();
                    mt.setMonth(e.getKey());
                    mt.setTotal(e.getValue());
                    return mt;
                }).toList();

        InsightsSummaryDTO summary = new InsightsSummaryDTO();
        summary.setTopMerchants(topMerchants);
        summary.setCategories(categories);
        summary.setMonthlyTrend(monthlyTrend);
        return summary;
    }

    private String mccToCategory(String mcc) {
        return switch (mcc) {
            case "6011" -> "Cash Withdrawal";
            case "5812" -> "Restaurants";
            case "5411" -> "Grocery Stores";
            default -> "Other";
        };
    }
}
