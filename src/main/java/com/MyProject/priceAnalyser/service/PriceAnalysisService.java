package com.MyProject.priceAnalyser.service;

import com.MyProject.priceAnalyser.DTOs.PriceAnalysisDTO;
import com.MyProject.priceAnalyser.model.MonitoredProduct;
import com.MyProject.priceAnalyser.model.PriceHistory;
import com.MyProject.priceAnalyser.repository.PriceHistoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PriceAnalysisService {

    private static final BigDecimal PROMO_THRESHOLD_PERCENT = new BigDecimal("-5.00");
    private static final BigDecimal EXPENSIVE_THRESHOLD_PERCENT = new BigDecimal("5.00");

    private final PriceHistoryRepository historyRepository;

    public PriceAnalysisService(PriceHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public PriceAnalysisDTO analyze(MonitoredProduct product) {
        List<PriceHistory> history = historyRepository.findByProductIdOrderByCheckedAtDesc(product.getId());

        if (history.isEmpty() || product.getCurrentPrice() == null) {
            return new PriceAnalysisDTO(
                    product.getId(),
                    product.getName(),
                    product.getCurrentPrice(),
                    null,
                    null,
                    null,
                    BigDecimal.ZERO,
                    history.size(),
                    "DADOS_INSUFICIENTES"
            );
        }

        BigDecimal current = product.getCurrentPrice();
        BigDecimal lowest = history.stream()
                .map(PriceHistory::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(current);

        BigDecimal highest = history.stream()
                .map(PriceHistory::getPrice)
                .max(BigDecimal::compareTo)
                .orElse(current);

        BigDecimal sum = history.stream()
                .map(PriceHistory::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal average = sum.divide(BigDecimal.valueOf(history.size()), 2, RoundingMode.HALF_UP);

        BigDecimal variationPercent = BigDecimal.ZERO;
        if (average.compareTo(BigDecimal.ZERO) > 0) {
            variationPercent = current.subtract(average)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(average, 2, RoundingMode.HALF_UP);
        }

        String verdict = resolveVerdict(history.size(), current, lowest, average, variationPercent);

        return new PriceAnalysisDTO(
                product.getId(),
                product.getName(),
                current,
                lowest,
                highest,
                average,
                variationPercent,
                history.size(),
                verdict
        );
    }

    private String resolveVerdict(int checksCount,
                                  BigDecimal current,
                                  BigDecimal lowest,
                                  BigDecimal average,
                                  BigDecimal variationPercent) {
        if (checksCount < 2) {
            return "DADOS_INSUFICIENTES";
        }
        if (current.compareTo(lowest) <= 0 && current.compareTo(average) < 0) {
            return "MENOR_PRECO_HISTORICO";
        }
        if (variationPercent.compareTo(PROMO_THRESHOLD_PERCENT) <= 0) {
            return "ABAIXO_DA_MEDIA";
        }
        if (variationPercent.compareTo(EXPENSIVE_THRESHOLD_PERCENT) >= 0) {
            return "ACIMA_DA_MEDIA";
        }
        return "NA_MEDIA";
    }
}

