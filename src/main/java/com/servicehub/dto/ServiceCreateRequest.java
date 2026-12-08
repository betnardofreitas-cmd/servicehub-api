package com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Publicação de serviço pelo prestador. O providerId vem do token, não do corpo.")
public record ServiceCreateRequest(
        @NotBlank(message = "O título é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        @Schema(example = "Instalação elétrica residencial") String title,

        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        @Schema(example = "Tomadas, disjuntores e fiação") String description,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Preço com no máximo 2 casas decimais")
        @Schema(example = "150.00") BigDecimal price,

        @NotBlank(message = "A categoria é obrigatória")
        @Size(max = 40, message = "A categoria deve ter no máximo 40 caracteres")
        @Schema(example = "ELETRICA") String category
) {}
