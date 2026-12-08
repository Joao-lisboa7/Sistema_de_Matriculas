package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.curso.model.Curso;
import com.sistemadematriculas.backend.curso.repository.CursoRepository;
import com.sistemadematriculas.backend.usuario.dto.CriarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AtualizarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class UsuarioServiceTests {

    private UsuarioRepository usuarioRepository;
    private CursoRepository cursoRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioRepository = org.mockito.Mockito.mock(UsuarioRepository.class);
        cursoRepository = org.mockito.Mockito.mock(CursoRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        when(cursoRepository.findById("curso-1"))
                .thenReturn(java.util.Optional.of(new Curso("curso-1", "Engenharia", 120)));
        usuarioService = new UsuarioService(usuarioRepository, cursoRepository, passwordEncoder);
    }

    @Test
    void criarArmazenaSenhaComHashERetornaRespostaSemCredencial() {
        when(usuarioRepository.existsByLogin("aluno1")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId("id-2");
            return usuario;
        });

        var response = usuarioService.criar(request());

        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertTrue(passwordEncoder.matches("senha-segura", captor.getValue().getSenhaHash()));
        assertEquals("curso-1", captor.getValue().getCursoId());
        assertEquals("Engenharia", captor.getValue().getCurso());
        assertEquals("id-2", response.id());
        assertEquals("aluno1", response.login());
    }

    @Test
    void novoAlunoSemCursoAssociadoRetorna400SemSalvar() {
        CriarUsuarioRequest request = new CriarUsuarioRequest(
                "aluno1", "Aluno", "aluno@example.test", Papel.ALUNO, "senha-segura",
                "2026001", null, "Engenharia antiga", null, null);

        ResponseStatusException erro = org.junit.jupiter.api.Assertions.assertThrows(
                ResponseStatusException.class, () -> usuarioService.criar(request));

        assertEquals(400, erro.getStatusCode().value());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void secretariaPodeAssociarCursoAAlunoLegado() {
        Usuario legado = new Usuario("id-legacy", "aluno1", "Aluno", "aluno@example.test", Papel.ALUNO, "hash");
        legado.setCurso("Engenharia antiga");
        when(usuarioRepository.findById("id-legacy")).thenReturn(java.util.Optional.of(legado));
        when(usuarioRepository.existsByLoginAndIdNot("aluno1", "id-legacy")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = usuarioService.atualizar("id-legacy", new AtualizarUsuarioRequest(
                "aluno1", "Aluno", "aluno@example.test", Papel.ALUNO, "2026001",
                "curso-1", "nome informado", null, null));

        assertEquals("curso-1", response.cursoId());
        assertEquals("Engenharia", response.curso());
        assertEquals("curso-1", legado.getCursoId());
    }

    @Test
    void loginExistenteRetorna409SemSalvar() {
        when(usuarioRepository.existsByLogin("aluno1")).thenReturn(true);

        try {
            usuarioService.criar(request());
        } catch (ResponseStatusException exception) {
            assertEquals(409, exception.getStatusCode().value());
            verify(usuarioRepository, never()).save(any());
            return;
        }
        throw new AssertionError("Esperava conflito para login duplicado.");
    }

    @Test
    void duplicidadeDetectadaPeloIndiceTambemRetorna409() {
        when(usuarioRepository.existsByLogin("aluno1")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenThrow(new DuplicateKeyException("duplicate"));

        try {
            usuarioService.criar(request());
        } catch (ResponseStatusException exception) {
            assertEquals(409, exception.getStatusCode().value());
            return;
        }
        throw new AssertionError("Esperava conflito para login duplicado.");
    }

    private CriarUsuarioRequest request() {
        return new CriarUsuarioRequest(
                "aluno1", "Aluno", "aluno@example.test", Papel.ALUNO, "senha-segura",
                "2026001", "curso-1", "texto legado", null, null);
    }
}
