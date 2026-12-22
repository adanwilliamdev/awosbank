package com.carrancabank.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/** Corpo do saque: como toda saída de dinheiro, exige a senha do titular. */
@Schema(description = "Valor do saque e senha de confirmação")
public record SaqueRequest(
        @Schema(description = "Valor em reais, até 2 casas decimais", example = "150.75") BigDecimal valor,
        @Schema(description = "Senha do titular") String senha) {
}
