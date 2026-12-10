package com.sistemadematriculas.backend.config;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class BootstrapAdminRunner implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String login;
    private final String password;

    public BootstrapAdminRunner(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin-login}") String login,
            @Value("${app.bootstrap.admin-password}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.login = login;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.existsByPapel(Papel.SECRETARIA)) {
            return;
        }
        if (!StringUtils.hasText(password)) {
            throw new IllegalStateException("APP_ADMIN_PASSWORD deve estar configurada para criar a secretaria inicial.");
        }

        Usuario secretaria = new Usuario();
        secretaria.setLogin(login);
        secretaria.setNome("Secretaria");
        secretaria.setPapel(Papel.SECRETARIA);
        secretaria.setSenhaHash(passwordEncoder.encode(password));
        usuarioRepository.save(secretaria);
    }
}
