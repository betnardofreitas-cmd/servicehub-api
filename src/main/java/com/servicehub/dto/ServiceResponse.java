package com.servicehub.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceResponse(Long id, Long providerId, String providerName, String title, String description,
                              BigDecimal price, String category, LocalDateTime createdAt) {}
