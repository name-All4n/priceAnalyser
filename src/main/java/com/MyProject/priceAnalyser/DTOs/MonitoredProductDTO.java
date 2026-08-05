package com.MyProject.priceAnalyser.DTOs;

import jakarta.validation.constraints.NotBlank;

public record MonitoredProductDTO(@NotBlank String name,
                                  @NotBlank String url,
                                  @NotBlank String cssSelector) {
}
