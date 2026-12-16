package com.MyProject.priceAnalyser.service;


import com.MyProject.priceAnalyser.model.MonitoredProduct;
import com.MyProject.priceAnalyser.model.PriceHistory;
import com.MyProject.priceAnalyser.repository.MonitoredProductRepository;
import com.MyProject.priceAnalyser.repository.PriceHistoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
public class PriceScraperService {

    private final MonitoredProductRepository productRepository;
    private final PriceHistoryRepository historyRepository;
    private final RestClient restClient;

    public PriceScraperService(MonitoredProductRepository productRepository,
                               PriceHistoryRepository historyRepository,
                               @Value("${scraper.playwright.url:http://localhost:8000}") String playwrightServiceUrl) {
        this.productRepository = productRepository;
        this.historyRepository = historyRepository;
        this.restClient = RestClient.builder()
                .baseUrl(playwrightServiceUrl)
                .build();
    }

    @Transactional
    public MonitoredProduct checkAndSavePrice(MonitoredProduct product) throws IOException {
        BigDecimal price = fetchPrice(product.getUrl(), product.getCssSelector());
        LocalDateTime now = LocalDateTime.now();

        product.setCurrentPrice(price);
        product.setLastUpdate(now);
        productRepository.save(product);

        historyRepository.save(new PriceHistory(product, price, now));
        log.info("Price saved successfully");

        return product;
    }

    public BigDecimal fetchPrice(String url, String cssSelector) throws IOException {
        try {
            return fetchPriceWithJsoup(url, cssSelector);
        } catch (IOException | RuntimeException jsoupError) {
            log.warn("Jsoup falhou para {} ({}). Tentando fallback com Playwright...", url, jsoupError.getMessage());
            return fetchPriceWithPlaywright(url, cssSelector);
        }
    }

    private BigDecimal fetchPriceWithJsoup(String url, String cssSelector) throws IOException {
        Document doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .timeout(10_000)
                .get();

        Element element = doc.selectFirst(cssSelector);
        if (element == null) {
            throw new IllegalStateException("Elemento não encontrado para o seletor CSS: " + cssSelector);
        }

        String rawPrice = "meta".equalsIgnoreCase(element.tagName())
                ? element.attr("content")
                : element.text();
        return parsePrice(rawPrice);
    }

    private BigDecimal fetchPriceWithPlaywright(String url, String cssSelector) {
        PlaywrightResponse response = restClient.post()
                .uri("/scrape")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new PlaywrightRequest(url, cssSelector))
                .retrieve()
                .body(PlaywrightResponse.class);

        if (response == null || response.rawPrice() == null || response.rawPrice().isBlank()) {
            throw new IllegalStateException("Serviço Playwright retornou resposta vazia para: " + url);
        }
        return parsePrice(response.rawPrice());
    }

    private record PlaywrightRequest(String url, String cssSelector) {}
    private record PlaywrightResponse(String rawPrice) {}

    private BigDecimal parsePrice(String rawText) {
        String cleaned = rawText.replaceAll("[^0-9.,]", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Não foi possível extrair um valor numérico de: " + rawText);
        }

        int lastComma = cleaned.lastIndexOf(',');
        int lastDot = cleaned.lastIndexOf('.');

        if (lastComma > -1 && lastDot > -1) {
            // O separador que aparece por último é o decimal (ex: 1.299,90 vs 1,299.90)
            if (lastComma > lastDot) {
                cleaned = cleaned.replace(".", "").replace(",", ".");
            } else {
                cleaned = cleaned.replace(",", "");
            }
        } else if (lastComma > -1) {
            // Apenas vírgula (padrão BR: 299,90)
            cleaned = cleaned.replace(",", ".");
        }

        return new BigDecimal(cleaned);
    }

}
