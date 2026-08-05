package com.MyProject.priceAnalyser.controller;

import com.MyProject.priceAnalyser.DTOs.MonitoredProductDTO;
import com.MyProject.priceAnalyser.DTOs.ProductDetailDTO;
import com.MyProject.priceAnalyser.model.MonitoredProduct;
import com.MyProject.priceAnalyser.repository.MonitoredProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final MonitoredProductRepository repository;

    public ProductController(MonitoredProductRepository repository) {
        this.repository = repository;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<ProductDetailDTO> monitoredProductRegister(@RequestBody @Valid MonitoredProductDTO data, UriComponentsBuilder uriBuilder){
        var product = new MonitoredProduct(data);
        repository.save(product);
        var uri = uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri();
        return ResponseEntity.created(uri).body(new ProductDetailDTO(product));
    }
}
