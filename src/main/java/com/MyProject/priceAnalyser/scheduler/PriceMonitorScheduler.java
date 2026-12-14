package com.MyProject.priceAnalyser.scheduler;

import com.MyProject.priceAnalyser.model.MonitoredProduct;
import com.MyProject.priceAnalyser.repository.MonitoredProductRepository;
import com.MyProject.priceAnalyser.service.PriceScraperService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class PriceMonitorScheduler {

    private final MonitoredProductRepository productRepository;
    private final PriceScraperService scraperService;

    public PriceMonitorScheduler(MonitoredProductRepository productRepository,
                                 PriceScraperService scraperService) {
        this.productRepository = productRepository;
        this.scraperService = scraperService;
    }

    @Scheduled(fixedRateString = "${price.monitor.interval-ms:3600000}")
    public void updateAllPrices() {
        List<MonitoredProduct> products = productRepository.findAll();
        if (products.isEmpty()) {
            return;
        }

        log.info("Iniciando verificação agendada de {} produto(s)...", products.size());
        for (MonitoredProduct product : products) {
            try {
                scraperService.checkAndSavePrice(product);
            } catch (Exception e) {
                log.error("Erro ao atualizar produto '{}' (id={}): {}",
                        product.getName(), product.getId(), e.getMessage());
            }
        }
    }
}

