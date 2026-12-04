package com.nicky.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "cotizador")
public record CotizadorProperties(
        BigDecimal tasaBase
) {
}
