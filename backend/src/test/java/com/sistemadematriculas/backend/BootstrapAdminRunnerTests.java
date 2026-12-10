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
import com.sistemadematriculas.backend.config.BootstrapAdminRunner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class BootstrapAdminRunnerTests {

    private UsuarioRepository usuarioRepository;
    private BCryptPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        usuarioRepository = org.mockito.Mockito.mock(UsuarioRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @Test
    void criaSecretariaInicialComSenhaHashSomenteQuandoNaoExiste() throws Exception {
        when(usuarioRepository.existsByPapel(Papel.SECRETARIA)).thenReturn(false);
        BootstrapAdminRunner runner =
                new BootstrapAdminRunner(usuarioRepository, passwordEncoder, "secretaria", "senha-segura");

        runner.run(new DefaultApplicationArguments(new String[0]));

        var captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("secretaria", captor.getValue().getLogin());
        assertTrue(passwordEncoder.matches("senha-segura", captor.getValue().getSenhaHash()));
    }

    @Test
    void naoCriaOutraSecretariaQuandoJaExiste() throws Exception {
        when(usuarioRepository.existsByPapel(Papel.SECRETARIA)).thenReturn(true);
        BootstrapAdminRunner runner =
                new BootstrapAdminRunner(usuarioRepository, passwordEncoder, "secretaria", "senha-segura");

        runner.run(new DefaultApplicationArguments(new String[0]));

        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}
