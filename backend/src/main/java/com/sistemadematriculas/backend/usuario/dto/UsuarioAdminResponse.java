package com.sistemadematriculas.backend.usuario.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sistemadematriculas.backend.auth.enums.Papel;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UsuarioAdminResponse(
        String id,
        String login,
        String nome,
        String email,
        Papel papel,
        boolean ativo,
        String matricula,
        String cursoId,
        String curso,
        String departamento,
        String cargo) {
}
