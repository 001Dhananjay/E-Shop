package com.drinkmart.dto.analytics;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Generic DTO for chart data — labels and corresponding values.
 * Suitable for line charts, bar charts, and pie charts.
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ChartDataResponse {

    private List<String> labels;
    private List<BigDecimal> values;
}
