package com.MyProject.priceAnalyser.model;

import com.MyProject.priceAnalyser.DTOs.MonitoredProductDTO;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@Entity
@Table(name="monitored_product")
public class MonitoredProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(columnDefinition = "TEXT")
    private String url;
    @Column(columnDefinition = "TEXT")
    private String cssSelector;
    private BigDecimal currentPrice;
    private LocalDateTime lastUpdate;

    public MonitoredProduct(MonitoredProductDTO data) {
        this.name = data.name();
        this.url = data.url();
        this.cssSelector = data.cssSelector();
    }
}
