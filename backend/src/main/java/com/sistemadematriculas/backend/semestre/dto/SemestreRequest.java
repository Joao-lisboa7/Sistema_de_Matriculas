package com.sistemadematriculas.backend.semestre.dto;

import jakarta.validation.constraints.NotNull;

public record SemestreRequest(
        @NotNull(message = "Campo obrigatório.") Integer ano,
        @NotNull(message = "Campo obrigatório.") Integer periodo) {
}
