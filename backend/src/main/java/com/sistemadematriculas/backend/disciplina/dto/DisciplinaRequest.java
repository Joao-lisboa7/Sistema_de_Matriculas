package com.sistemadematriculas.backend.disciplina.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DisciplinaRequest(
        @NotBlank(message = "Campo obrigatório.") String codigo,
        @NotBlank(message = "Campo obrigatório.") String nome,
        @NotNull(message = "Campo obrigatório.") @Positive(message = "Deve ser positivo.") Integer creditos,
        @NotBlank(message = "Campo obrigatório.") String cursoId) {
}
