package com.sistemadematriculas.backend.matricula.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record MatriculaRequest(
        @NotEmpty(message = "Informe ao menos uma disciplina.")
                List<@NotBlank(message = "Identificador obrigatório.") String> disciplinaIds) {
}
