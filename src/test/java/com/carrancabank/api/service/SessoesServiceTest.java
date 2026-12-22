package com.carrancabank.api.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.MapSession;

import java.util.Map;

import static org.mockito.Mockito.*;

class SessoesServiceTest {

    @Test
    @SuppressWarnings("unchecked")
    void encerraTodasAsSessoesDoEmail() {
        FindByIndexNameSessionRepository<MapSession> repo = mock(FindByIndexNameSessionRepository.class);
        ObjectProvider<FindByIndexNameSessionRepository<? extends org.springframework.session.Session>> provider =
                mock(ObjectProvider.class);
        doReturn(repo).when(provider).getIfAvailable();
        when(repo.findByPrincipalName("a@b.com")).thenReturn(Map.of("s1", new MapSession(), "s2", new MapSession()));

        new SessoesService(provider).encerrarTodas("a@b.com");

        verify(repo).deleteById("s1");
        verify(repo).deleteById("s2");
    }
}
