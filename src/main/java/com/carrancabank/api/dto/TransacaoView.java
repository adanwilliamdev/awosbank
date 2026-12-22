package com.carrancabank.api.dto;

import com.carrancabank.api.domain.model.Transacao;

public record TransacaoView(Transacao transacao, boolean entrada, String descricao) {
}