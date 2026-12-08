package com.servicehub.dto;

import com.servicehub.model.RequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "O novo status é obrigatório")
        @Schema(example = "ACCEPTED") RequestStatus status
) {}
