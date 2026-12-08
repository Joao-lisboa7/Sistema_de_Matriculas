package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.notificacao.model.NotificacaoAluno;
import com.sistemadematriculas.backend.notificacao.repository.NotificacaoAlunoRepository;
import com.sistemadematriculas.backend.notificacao.service.NotificacaoAlunoService;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class NotificacaoAlunoServiceTests {

    private UsuarioService usuarioService;
    private NotificacaoAlunoRepository notificacaoRepository;
    private NotificacaoAlunoService service;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        notificacaoRepository = mock(NotificacaoAlunoRepository.class);
        service = new NotificacaoAlunoService(usuarioService, notificacaoRepository);
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(
                new Usuario("aluno-1", "aluno.login", "Aluno", "aluno@test", Papel.ALUNO, "hash"));
    }

    @Test
    void listaSomenteNotificacoesDoAlunoDaSessao() {
        when(notificacaoRepository.findByAlunoIdOrderByCriadaEmDesc("aluno-1"))
                .thenReturn(List.of(notificacao("n-1", "aluno-1")));

        var result = service.listar("aluno.login");

        assertEquals(1, result.size());
        assertEquals("n-1", result.getFirst().id());
        assertEquals("sem-1", result.getFirst().semestreId());
        verify(notificacaoRepository).findByAlunoIdOrderByCriadaEmDesc("aluno-1");
    }

    @Test
    void marcaComoLidaApenasNotificacaoPropria() {
        NotificacaoAluno propria = notificacao("n-1", "aluno-1");
        when(notificacaoRepository.findById("n-1")).thenReturn(Optional.of(propria));
        when(notificacaoRepository.save(propria)).thenReturn(propria);

        var response = service.marcarLida("aluno.login", "n-1");

        assertTrue(response.lida());
        verify(notificacaoRepository).save(propria);

        NotificacaoAluno alheia = notificacao("n-other", "aluno-2");
        when(notificacaoRepository.findById("n-other")).thenReturn(Optional.of(alheia));
        ResponseStatusException forbidden =
                org.junit.jupiter.api.Assertions.assertThrows(
                        ResponseStatusException.class, () -> service.marcarLida("aluno.login", "n-other"));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
        verify(notificacaoRepository, never()).save(alheia);
    }

    @Test
    void notificacaoInexistenteRetorna404() {
        when(notificacaoRepository.findById("missing")).thenReturn(Optional.empty());

        ResponseStatusException missing = org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class, () -> service.marcarLida("aluno.login", "missing"));

        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
    }

    private NotificacaoAluno notificacao(String id, String alunoId) {
        return new NotificacaoAluno(
                id,
                alunoId,
                "Disciplina cancelada",
                "A disciplina foi cancelada neste semestre.",
                Instant.parse("2026-12-01T10:00:00Z"),
                false,
                "sem-1",
                "disc-1");
    }
}
