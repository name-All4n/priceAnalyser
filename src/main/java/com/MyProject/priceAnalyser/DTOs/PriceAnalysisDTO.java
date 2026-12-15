package com.MyProject.priceAnalyser.DTOs;

import java.math.BigDecimal;

public record PriceAnalysisDTO(
        Long productId,
        String productName,
        BigDecimal currentPrice,
        BigDecimal lowestPrice,
        BigDecimal highestPrice,
        BigDecimal averagePrice,
        BigDecimal variationFromAveragePercent,
        int checksCount,
        String verdict
) {
}
