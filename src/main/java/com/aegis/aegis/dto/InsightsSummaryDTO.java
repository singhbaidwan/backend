package com.aegis.aegis.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InsightsSummaryDTO {
    private List<TopMerchant> topMerchants;
    private List<CategorySummary> categories;
    private List<MonthlyTrend> monthlyTrend;

    @Getter
    @Setter
    public static class TopMerchant {
        private String merchant;
        private BigDecimal total;
        // getters/setters
    }

    @Getter
    @Setter
    public static class CategorySummary {
        private String mcc;
        private String category;
        private BigDecimal total;
        // getters/setters
    }

    @Getter
    @Setter
    public static class MonthlyTrend {
        private String month; // YYYY-MM
        private BigDecimal total;
        // getters/setters
    }

}
