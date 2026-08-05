package com.MyProject.priceAnalyser.repository;

import com.MyProject.priceAnalyser.model.MonitoredProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredProductRepository extends JpaRepository<MonitoredProduct, Long> {
}
