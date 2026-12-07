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
import com.sistemadematriculas.backend.usuario.dto.CriarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

class UsuarioServiceTests {

    private UsuarioRepository usuarioRepository;
    private BCryptPasswordEncoder passwordEncoder;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioRepository = org.mockito.Mockito.mock(UsuarioRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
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
        assertEquals("id-2", response.id());
        assertEquals("aluno1", response.login());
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
                "2026001", "Engenharia", null, null);
    }
}
