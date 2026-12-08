package com.sistemadematriculas.backend.semestre.dto;

import jakarta.validation.constraints.NotBlank;

public record AtribuicaoDocenteItemRequest(
        @NotBlank(message = "Campo obrigatório.") String disciplinaId,
        @NotBlank(message = "Campo obrigatório.") String professorId) {
}
