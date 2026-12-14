package com.MyProject.priceAnalyser.repository;

import com.MyProject.priceAnalyser.model.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Integer> {
    List<PriceHistory> findByProductIdOrderByCheckedAtDesc(Long productId);
}
