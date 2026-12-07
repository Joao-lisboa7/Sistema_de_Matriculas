package com.sistemadematriculas.backend.usuario.dto;

import com.sistemadematriculas.backend.auth.enums.Papel;

public record UsuarioResponse(String id, String login, String nome, String email, Papel papel) {
}
