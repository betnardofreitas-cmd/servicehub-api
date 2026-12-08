package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Contratação de um serviço pelo cliente. O totalPrice é copiado do serviço.")
public record ServiceRequestCreate(
        @NotNull(message = "O serviço é obrigatório")
        @Schema(example = "1") Long serviceId,

        @NotNull(message = "A data agendada é obrigatória")
        @Future(message = "A data agendada deve estar no futuro")
        @Schema(example = "2026-12-20T09:00:00") LocalDateTime scheduledAt,

        @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres")
        @Schema(example = "Apartamento 302") String notes
) {}
