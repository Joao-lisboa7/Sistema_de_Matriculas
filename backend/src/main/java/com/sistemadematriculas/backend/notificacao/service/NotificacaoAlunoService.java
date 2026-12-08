package com.sistemadematriculas.backend.notificacao.service;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.notificacao.dto.NotificacaoAlunoResponse;
import com.sistemadematriculas.backend.notificacao.model.NotificacaoAluno;
import com.sistemadematriculas.backend.notificacao.repository.NotificacaoAlunoRepository;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NotificacaoAlunoService {

    private final UsuarioService usuarioService;
    private final NotificacaoAlunoRepository notificacaoRepository;

    public NotificacaoAlunoService(
            UsuarioService usuarioService, NotificacaoAlunoRepository notificacaoRepository) {
        this.usuarioService = usuarioService;
        this.notificacaoRepository = notificacaoRepository;
    }

    public List<NotificacaoAlunoResponse> listar(String login) {
        Usuario aluno = buscarAluno(login);
        return notificacaoRepository.findByAlunoIdOrderByCriadaEmDesc(aluno.getId()).stream()
                .map(this::response)
                .toList();
    }

    public NotificacaoAlunoResponse marcarLida(String login, String notificacaoId) {
        Usuario aluno = buscarAluno(login);
        NotificacaoAluno notificacao = notificacaoRepository.findById(notificacaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada."));
        if (!Objects.equals(notificacao.getAlunoId(), aluno.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "A notificação pertence a outro aluno.");
        }
        notificacao.setLida(true);
        return response(notificacaoRepository.save(notificacao));
    }

    private Usuario buscarAluno(String login) {
        Usuario usuario = usuarioService.buscarPorLogin(login);
        if (usuario.getPapel() != Papel.ALUNO) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso não permitido.");
        }
        return usuario;
    }

    private NotificacaoAlunoResponse response(NotificacaoAluno notificacao) {
        return new NotificacaoAlunoResponse(
                notificacao.getId(),
                notificacao.getTitulo(),
                notificacao.getMensagem(),
                notificacao.getCriadaEm(),
                notificacao.isLida(),
                notificacao.getSemestreId(),
                notificacao.getDisciplinaId());
    }
}
