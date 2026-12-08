package com.servicehub.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceRequestResponse(Long id, Long serviceId, String serviceTitle, Long clientId, Long providerId,
                                     LocalDateTime scheduledAt, String notes, BigDecimal totalPrice, String status,
                                     LocalDateTime createdAt, LocalDateTime updatedAt) {}
