package com.MyProject.priceAnalyser.controller;

import com.MyProject.priceAnalyser.DTOs.MonitoredProductDTO;
import com.MyProject.priceAnalyser.DTOs.PriceAnalysisDTO;
import com.MyProject.priceAnalyser.DTOs.PriceHistoryDTO;
import com.MyProject.priceAnalyser.DTOs.ProductDetailDTO;
import com.MyProject.priceAnalyser.model.MonitoredProduct;
import com.MyProject.priceAnalyser.repository.MonitoredProductRepository;
import com.MyProject.priceAnalyser.repository.PriceHistoryRepository;
import com.MyProject.priceAnalyser.service.PriceAnalysisService;
import com.MyProject.priceAnalyser.service.PriceScraperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final MonitoredProductRepository repository;
    private final PriceHistoryRepository historyRepository;
    private final PriceScraperService scraperService;
    private final PriceAnalysisService analysisService;

    public ProductController(MonitoredProductRepository repository,
                             PriceHistoryRepository historyRepository,
                             PriceScraperService scraperService,
                             PriceAnalysisService analysisService) {
        this.repository = repository;
        this.historyRepository = historyRepository;
        this.scraperService = scraperService;
        this.analysisService = analysisService;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<ProductDetailDTO> monitoredProductRegister(@RequestBody @Valid MonitoredProductDTO data, UriComponentsBuilder uriBuilder){
        var product = new MonitoredProduct(data);
        repository.save(product);
        var uri = uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri();
        return ResponseEntity.created(uri).body(new ProductDetailDTO(product));
    }

    @GetMapping
    public ResponseEntity<List<ProductDetailDTO>> listAll(){
        var products = repository.findAll().stream()
                .map(ProductDetailDTO::new).toList();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDetailDTO> findById(@PathVariable Long id) {
        var product = findProductOrThrow(id);
        return ResponseEntity.ok(new ProductDetailDTO(product));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<PriceHistoryDTO>> getHistory(@PathVariable Long id) {
        findProductOrThrow(id);
        var history = historyRepository.findByProductIdOrderByCheckedAtDesc(id).stream()
                .map(PriceHistoryDTO::new)
                .toList();
        return ResponseEntity.ok(history);
    }

    @PostMapping("/{id}/check")
    public ResponseEntity<ProductDetailDTO> checkPriceNow(@PathVariable Long id) {
        var product = findProductOrThrow(id);
        try {
            var updated = scraperService.checkAndSavePrice(product);
            return ResponseEntity.ok(new ProductDetailDTO(updated));
        } catch (IOException | RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Falha ao coletar preço: " + e.getMessage(), e);
        }
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        var product = findProductOrThrow(id);
        repository.delete(product);
        return ResponseEntity.noContent().build();
    }

    private MonitoredProduct findProductOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado"));
    }

    @GetMapping("/{id}/analysis")
    public ResponseEntity<PriceAnalysisDTO> analyze(@PathVariable Long id) {
        var product = findProductOrThrow(id);
        return ResponseEntity.ok(analysisService.analyze(product));
    }

}
