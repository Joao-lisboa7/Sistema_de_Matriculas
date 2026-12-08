package com.sistemadematriculas.backend.usuario.service;

import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.repository.UsuarioRepository;
import com.sistemadematriculas.backend.curso.model.Curso;
import com.sistemadematriculas.backend.curso.repository.CursoRepository;
import com.sistemadematriculas.backend.usuario.dto.AlterarSenhaUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AtualizarStatusUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AtualizarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.CriarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.UsuarioAdminResponse;
import com.sistemadematriculas.backend.usuario.dto.UsuarioResponse;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository, CursoRepository cursoRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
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
        aplicarCurso(usuario, request.papel(), request.cursoId(), request.curso(), true);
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

    public List<UsuarioAdminResponse> listar() {
        return usuarioRepository.findAll().stream().map(this::adminResponse).toList();
    }

    public UsuarioAdminResponse atualizar(String id, AtualizarUsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        if (usuarioRepository.existsByLoginAndIdNot(request.login(), id)) {
            throw loginEmUso();
        }

        usuario.setLogin(request.login());
        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setPapel(request.papel());
        usuario.setMatricula(request.matricula());
        String cursoId = request.cursoId() == null ? usuario.getCursoId() : request.cursoId();
        aplicarCurso(usuario, request.papel(), cursoId, request.curso(), false);
        usuario.setDepartamento(request.departamento());
        usuario.setCargo(request.cargo());

        try {
            return adminResponse(usuarioRepository.save(usuario));
        } catch (DuplicateKeyException exception) {
            throw loginEmUso(exception);
        }
    }

    public UsuarioAdminResponse atualizarStatus(String id, AtualizarStatusUsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        usuario.setAtivo(request.ativo());
        return adminResponse(usuarioRepository.save(usuario));
    }

    public void alterarSenha(String id, AlterarSenhaUsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        usuarioRepository.save(usuario);
    }

    private Usuario buscarPorId(String id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado."));
    }

    private void aplicarCurso(Usuario usuario, Papel papel, String cursoId, String cursoTexto, boolean novo) {
        if (papel != Papel.ALUNO) {
            usuario.setCursoId(null);
            usuario.setCurso(cursoTexto);
            return;
        }

        if (cursoId == null || cursoId.isBlank()) {
            if (novo) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aluno deve estar associado a um curso.");
            }
            usuario.setCursoId(null);
            usuario.setCurso(cursoTexto);
            return;
        }

        Curso curso = cursoRepository.findById(cursoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado."));
        usuario.setCursoId(curso.getId());
        usuario.setCurso(curso.getNome());
    }

    private ResponseStatusException loginEmUso() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse login.");
    }

    private ResponseStatusException loginEmUso(DuplicateKeyException cause) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com esse login.", cause);
    }

    private UsuarioAdminResponse adminResponse(Usuario usuario) {
        return new UsuarioAdminResponse(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPapel(),
                usuario.isAtivo(),
                usuario.getMatricula(),
                usuario.getCursoId(),
                usuario.getCurso(),
                usuario.getDepartamento(),
                usuario.getCargo());
    }
}
