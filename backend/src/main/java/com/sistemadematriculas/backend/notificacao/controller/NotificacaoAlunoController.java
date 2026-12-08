package com.sistemadematriculas.backend.notificacao.controller;

import com.sistemadematriculas.backend.notificacao.dto.MarcarNotificacaoLidaRequest;
import com.sistemadematriculas.backend.notificacao.dto.NotificacaoAlunoResponse;
import com.sistemadematriculas.backend.notificacao.service.NotificacaoAlunoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aluno/notificacoes")
public class NotificacaoAlunoController {

    private final NotificacaoAlunoService notificacaoService;

    public NotificacaoAlunoController(NotificacaoAlunoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    public List<NotificacaoAlunoResponse> listar(Authentication authentication) {
        return notificacaoService.listar(authentication.getName());
    }

    @PatchMapping("/{notificacaoId}/lida")
    public NotificacaoAlunoResponse marcarLida(
            Authentication authentication,
            @PathVariable String notificacaoId,
            @Valid @RequestBody MarcarNotificacaoLidaRequest request) {
        return notificacaoService.marcarLida(authentication.getName(), notificacaoId);
    }
}
