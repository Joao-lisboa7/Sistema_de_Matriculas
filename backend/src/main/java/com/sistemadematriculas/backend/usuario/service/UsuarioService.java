package com.sistemadematriculas.backend.usuario.service;

import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.usuario.dto.CriarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.UsuarioResponse;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
    }

    public UsuarioResponse criar(CriarUsuarioRequest request) {
        if (usuarioRepository.existsByLogin(request.login())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse login.");
        }

        Usuario usuario = new Usuario();
        usuario.setLogin(request.login());
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setPapel(request.papel());
        usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        usuario.setMatricula(request.matricula());
        usuario.setCurso(request.curso());
        usuario.setDepartamento(request.departamento());
        usuario.setCargo(request.cargo());

        Usuario salvo;
        try {
            salvo = usuarioRepository.save(usuario);
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse login.", exception);
        }
        return new UsuarioResponse(salvo.getId(), salvo.getLogin(), salvo.getNome(), salvo.getEmail(), salvo.getPapel());
    }
}
