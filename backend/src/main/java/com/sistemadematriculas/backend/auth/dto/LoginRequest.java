package com.sistemadematriculas.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Campo obrigatório.") String login,
        @NotBlank(message = "Campo obrigatório.") String senha) {
}
