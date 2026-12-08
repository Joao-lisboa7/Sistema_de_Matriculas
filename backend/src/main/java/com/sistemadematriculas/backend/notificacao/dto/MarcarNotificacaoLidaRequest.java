package com.sistemadematriculas.backend.notificacao.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record MarcarNotificacaoLidaRequest(
        @NotNull(message = "Campo obrigatório.") @AssertTrue(message = "A notificação deve ser marcada como lida.")
                Boolean lida) {
}
