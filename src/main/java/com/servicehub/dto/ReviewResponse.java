package com.servicehub.dto;

import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long serviceRequestId, Long serviceId, Long clientId, String clientName,
                             int rating, String comment, LocalDateTime createdAt) {}
