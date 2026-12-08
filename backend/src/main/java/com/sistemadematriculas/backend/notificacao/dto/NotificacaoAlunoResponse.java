package com.sistemadematriculas.backend.notificacao.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NotificacaoAlunoResponse(
        String id,
        String titulo,
        String mensagem,
        Instant criadaEm,
        boolean lida,
        String semestreId,
        String disciplinaId) {
}
