package com.sistemadematriculas.backend.usuario.dto;

import jakarta.validation.constraints.NotNull;

public record AtualizarStatusUsuarioRequest(@NotNull(message = "Campo obrigatório.") Boolean ativo) {
}
