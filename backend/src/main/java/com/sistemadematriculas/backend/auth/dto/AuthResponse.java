package com.sistemadematriculas.backend.auth.dto;

import com.sistemadematriculas.backend.auth.enums.Papel;

public record AuthResponse(String id, String nome, Papel papel) {
}
