package com.carrancabank.api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;

/**
 * Encerra todas as sessões de um login. A sessão identifica o cliente pelo e-mail: sem isto, uma sessão
 * antiga passaria a enxergar a conta de quem cadastrasse depois o e-mail liberado.
 */
@Service
@RequiredArgsConstructor
public class SessoesService {

    private final ObjectProvider<FindByIndexNameSessionRepository<? extends Session>> repositorio;

    public void encerrarTodas(String email) {
        FindByIndexNameSessionRepository<? extends Session> sessoes = repositorio.getIfAvailable();
        if (sessoes == null) {
            return; // sessão apenas em memória (testes rápidos)
        }
        sessoes.findByPrincipalName(email).keySet().forEach(sessoes::deleteById);
    }
}
