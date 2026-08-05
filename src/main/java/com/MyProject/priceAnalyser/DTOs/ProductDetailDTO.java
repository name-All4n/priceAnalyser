package com.MyProject.priceAnalyser.DTOs;

import com.MyProject.priceAnalyser.model.MonitoredProduct;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductDetailDTO(Long id,
                               String name,
                               String url,
                               String cssSelector,
                               BigDecimal currentPrice,
                               LocalDateTime lastUpdate) {

    public ProductDetailDTO(MonitoredProduct product) {
        this(product.getId(),
                product.getName(),
                product.getUrl(),
                product.getCssSelector(),
                product.getCurrentPrice(),
                product.getLastUpdate());
    }
}
