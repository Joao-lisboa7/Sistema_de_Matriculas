package com.sistemadematriculas.backend.auth.dto;

import com.sistemadematriculas.backend.auth.enums.Papel;

public record AuthMeResponse(String id, String login, String nome, Papel papel) {
}
