package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "A nota é obrigatória")
        @Min(value = 1, message = "A nota mínima é 1")
        @Max(value = 5, message = "A nota máxima é 5")
        @Schema(example = "5") Integer rating,

        @Size(max = 1000, message = "O comentário deve ter no máximo 1000 caracteres")
        @Schema(example = "Pontual e caprichoso.") String comment
) {}
