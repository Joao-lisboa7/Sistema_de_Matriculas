package com.sistemadematriculas.backend.usuario.dto;

import com.sistemadematriculas.backend.auth.enums.Papel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarUsuarioRequest(
        @NotBlank(message = "Campo obrigatório.") String login,
        @NotBlank(message = "Campo obrigatório.") String nome,
        @NotBlank(message = "Campo obrigatório.") @Email(message = "E-mail inválido.") String email,
        @NotNull(message = "Campo obrigatório.") Papel papel,
        @NotBlank(message = "Campo obrigatório.") String senha,
        String matricula,
        String cursoId,
        String curso,
        String departamento,
        String cargo) {
}
