package com.sistemadematriculas.backend.usuario.dto;

import jakarta.validation.constraints.NotBlank;

public record AlterarSenhaUsuarioRequest(@NotBlank(message = "Campo obrigatório.") String senha) {
}
