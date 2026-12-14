package com.MyProject.priceAnalyser.DTOs;

import com.MyProject.priceAnalyser.model.PriceHistory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceHistoryDTO(BigDecimal price, LocalDateTime checkedAt) {
    public PriceHistoryDTO(PriceHistory history) {
        this(history.getPrice(), history.getCheckedAt());
    }
}
