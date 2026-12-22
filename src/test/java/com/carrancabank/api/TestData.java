package com.carrancabank.api;

import com.carrancabank.api.domain.enums.TipoConta;
import com.carrancabank.api.domain.model.Usuario;
import com.carrancabank.api.dto.CadastroDTO;
import com.carrancabank.api.service.UsuarioService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Utilitários para criar usuários válidos e únicos nos testes de integração. */
public final class TestData {

    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    private TestData() {}

    /** Gera um CPF válido (com dígitos verificadores corretos) a partir de uma semente. */
    public static String cpfValido(int seed) {
        String base = String.format("%09d", 100_000_000 + seed);
        int d1 = digito(base, 10);
        int d2 = digito(base + d1, 11);
        return base + d1 + d2;
    }

    private static int digito(String s, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < s.length(); i++) soma += (s.charAt(i) - '0') * (pesoInicial - i);
        int r = (soma * 10) % 11;
        return r == 10 ? 0 : r;
    }

    public static Usuario novoUsuario(UsuarioService service, String senha) {
        int n = SEQ.incrementAndGet();
        CadastroDTO dto = new CadastroDTO();
        dto.setNomeCompleto("Usuario Teste " + n);
        dto.setCpfCnpj(cpfValido(n));
        dto.setEmail("teste" + n + "@carrancabank.test");
        dto.setSenha(senha);
        dto.setConfirmarSenha(senha);
        dto.setTipoConta(TipoConta.CORRENTE);
        return service.cadastrar(dto);
    }

    /** Semente única (por JVM) para gerar CPF/e-mail que não colidem com os de outros testes. */
    public static int proximaSemente() {
        return SEQ.incrementAndGet();
    }

    public static CadastroDTO cadastroDto(int semente, String email, String cpf, String senha) {
        CadastroDTO dto = new CadastroDTO();
        dto.setNomeCompleto("Usuario Teste " + semente);
        dto.setCpfCnpj(cpf);
        dto.setEmail(email);
        dto.setSenha(senha);
        dto.setConfirmarSenha(senha);
        dto.setTipoConta(TipoConta.CORRENTE);
        return dto;
    }

    /**
     * Dispara os cadastros ao mesmo tempo (largada sincronizada, uma thread por cadastro) e devolve, na
     * mesma ordem de {@code dtos}, o {@link Usuario} criado ou a exceção que o cadastro lançou.
     */
    public static List<Object> cadastrarEmParalelo(UsuarioService service, List<CadastroDTO> dtos) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(dtos.size());
        try {
            CountDownLatch largada = new CountDownLatch(1);
            List<Future<Object>> futuros = new ArrayList<>();
            for (CadastroDTO dto : dtos) {
                futuros.add(pool.submit(() -> {
                    largada.await();
                    try {
                        return service.cadastrar(dto);
                    } catch (Throwable erro) {
                        return erro;
                    }
                }));
            }
            largada.countDown();
            List<Object> resultados = new ArrayList<>();
            for (Future<Object> futuro : futuros) {
                resultados.add(futuro.get(60, TimeUnit.SECONDS));
            }
            return resultados;
        } finally {
            pool.shutdownNow();
        }
    }
}
